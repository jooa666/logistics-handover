package com.logistics.service;

import com.logistics.dao.CourierDao;
import com.logistics.dao.DeliveryAttemptDao;
import com.logistics.dao.PackageDao;
import com.logistics.entity.DeliveryAttempt;
import com.logistics.entity.PackageStatus;
import com.logistics.entity.Courier;
import com.logistics.entity.CourierStatus;
import com.logistics.entity.Package;
import com.logistics.entity.FailCategory;
import com.logistics.entity.ReviewStatus;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DeliveryAttemptService {
    public static final String RESULT_SIGNED = "SIGNED";
    public static final String RESULT_FAILED = "FAILED";

    private final DeliveryAttemptDao attemptDao = new DeliveryAttemptDao();
    private final PackageDao packageDao = new PackageDao();
    private final CourierDao courierDao = new CourierDao();

    /** 分配包裹给配送员 */
    public DeliveryAttempt assign(String packageCode, String courierCode,
                                  String assignDate, String assignTime) {
        if (assignDate == null || assignDate.isBlank()) {
            throw new IllegalArgumentException("业务日期不能为空");
        }
        try {
            LocalDate.parse(assignDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("业务日期格式应为 yyyy-MM-dd");
        }

        Package pkg = packageDao.findByCode(packageCode);
        if (pkg == null) throw new IllegalArgumentException("包裹不存在：" + packageCode);
        if (pkg.getStatus() != PackageStatus.WAIT_ASSIGN
                && pkg.getStatus() != PackageStatus.RETURNED) {
            throw new IllegalArgumentException("包裹当前状态不可分配：" + pkg.getStatus().getLabel());
        }
        if (pkg.getReviewStatus() == ReviewStatus.PENDING) {
            throw new IllegalArgumentException("该包裹处于人工核查中，请先解除核查再分配");
        }
        Courier courier = courierDao.findByCode(courierCode);
        if (courier == null) throw new IllegalArgumentException("配送员不存在：" + courierCode);
        if (courier.getStatus() != CourierStatus.ACTIVE) {
            throw new IllegalArgumentException("配送员已停用：" + courierCode);
        }
        if (attemptDao.findActiveByPackage(packageCode) != null) {
            throw new IllegalArgumentException("该包裹已有进行中的配送任务");
        }
        int count = attemptDao.countByCourierAndDate(courierCode, assignDate);
        if (count + 1 > courier.getDailyLimit()) {
            throw new IllegalArgumentException("超出当日上限 " + courier.getDailyLimit() + " 件");
        }

        DeliveryAttempt a = new DeliveryAttempt("A" + System.currentTimeMillis(),
                packageCode, courierCode);
        a.setAssignDate(assignDate);
        a.setAssignTime(assignTime);

        attemptDao.insert(a);
        packageDao.updateStatus(packageCode, PackageStatus.ASSIGNED);
        return a;
    }

    /** 领取确认 */
    public void pickup(String attemptCode, String pickupTime) {
        DeliveryAttempt a = attemptDao.findByCode(attemptCode);
        if (a == null) throw new IllegalArgumentException("配送任务不存在：" + attemptCode);
        if (a.getPickupTime() != null) throw new IllegalArgumentException("该任务已领取");
        if (a.getResult() != null) throw new IllegalArgumentException("该任务已登记结果");

        a.setPickupTime(pickupTime);
        attemptDao.update(a);
        packageDao.updateStatus(a.getPackageCode(), PackageStatus.DELIVERING);
    }

    /** 登记签收 */
    public void sign(String attemptCode) {
        DeliveryAttempt a = attemptDao.findByCode(attemptCode);
        if (a == null) throw new IllegalArgumentException("配送任务不存在：" + attemptCode);
        if (a.getPickupTime() == null) throw new IllegalArgumentException("未领取，不能登记签收");
        if (a.getResult() != null) throw new IllegalArgumentException("该任务已登记结果");

        a.setResult(RESULT_SIGNED);
        attemptDao.update(a);
        packageDao.updateStatus(a.getPackageCode(), PackageStatus.SIGNED);
    }

    /** 登记失败（V2.0：必须选失败原因分类） */
    public void fail(String attemptCode, FailCategory category, String failReason) {
        DeliveryAttempt a = attemptDao.findByCode(attemptCode);
        if (a == null) throw new IllegalArgumentException("配送任务不存在：" + attemptCode);
        if (a.getPickupTime() == null) throw new IllegalArgumentException("未领取，不能登记失败");
        if (a.getResult() != null) throw new IllegalArgumentException("该任务已登记结果");
        if (category == null) throw new IllegalArgumentException("失败原因分类不能为空");
        if (failReason == null || failReason.isBlank()) {
            throw new IllegalArgumentException("失败原因不能为空");
        }

        a.setResult(RESULT_FAILED);
        a.setFailReason(failReason);
        a.setFailCategory(category.name());
        attemptDao.update(a);
        packageDao.updateStatus(a.getPackageCode(), PackageStatus.WAIT_RETURN);

        // V2.0：连续两次「地址问题」失败 → 转人工核查
        if (category == FailCategory.ADDRESS && shouldEnterReview(a.getPackageCode())) {
            packageDao.updateReviewStatus(a.getPackageCode(), ReviewStatus.PENDING);
        }
    }

    /** 连续两次「地址问题」失败 → 需要人工核查 */
    private boolean shouldEnterReview(String packageCode) {
        List<DeliveryAttempt> recent = attemptDao.findRecentFailedByPackage(packageCode, 2);
        if (recent.size() < 2) return false;
        for (DeliveryAttempt r : recent) {
            if (!FailCategory.ADDRESS.name().equals(r.getFailCategory())) return false;
        }
        return true;
    }

    /** 退回交接：失败包裹实际退回后，才允许重新分配 */
    public void returnHandover(String attemptCode, String returnTime) {
        DeliveryAttempt a = attemptDao.findByCode(attemptCode);
        if (a == null) throw new IllegalArgumentException("配送任务不存在：" + attemptCode);
        if (!RESULT_FAILED.equals(a.getResult())) {
            throw new IllegalArgumentException("该任务未登记失败，不能退回");
        }
        if (a.getReturnTime() != null) throw new IllegalArgumentException("该包裹已办理退回");

        a.setReturnTime(returnTime);
        attemptDao.update(a);
        packageDao.updateStatus(a.getPackageCode(), PackageStatus.RETURNED);
    }

    /** 按配送员 + 日期统计，返回可读文本 */
    public String statsByCourierAndDate(String courierCode, String date) {
        List<DeliveryAttempt> list = attemptDao.findByCourierAndDate(courierCode, date);
        int pickupCount = 0, signedCount = 0, failedCount = 0, returnedCount = 0;
        for (DeliveryAttempt a : list) {
            if (a.getPickupTime() != null) pickupCount++;
            if (RESULT_SIGNED.equals(a.getResult())) signedCount++;
            if (RESULT_FAILED.equals(a.getResult())) failedCount++;
            if (a.getReturnTime() != null) returnedCount++;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("配送员：").append(courierCode).append("\n");
        sb.append("日期：").append(date).append("\n\n");
        sb.append("领取数：").append(pickupCount).append("\n");
        sb.append("签收数：").append(signedCount).append("\n");
        sb.append("失败数：").append(failedCount).append("\n");
        sb.append("实际退回数：").append(returnedCount).append("\n");
        if (pickupCount == 0) {
            sb.append("成功率：暂无数据\n");
        } else {
            sb.append("成功率：").append(String.format("%.2f%%", signedCount * 100.0 / pickupCount)).append("\n");
        }
        sb.append("\n");
        if (pickupCount == signedCount + returnedCount) {
            sb.append("对账：通过（领取数 = 签收数 + 退回数）");
        } else {
            int unfinished = pickupCount - signedCount - returnedCount;
            sb.append("对账：未通过，还有 ").append(unfinished).append(" 件未完结，不能关闭任务");
        }
        return sb.toString();
    }
}
