package com.example.Library_Management_System.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Class Xử lý ngày/giờ
public final class DateUtils {
    //Định dạng ngày tháng chuẩn
    public static final String DATE_PATTERN = "dd/MM/yyyy";
    //Tạo sẵn bộ format thời gian từ DATE_PATTERN.
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);

    // Vì tất cả các method trong class này đều là static,
    // chỉ cần gọi DateUtils.format(...) mà không bao giờ cần tạo đối tượng bằng từ khóa new (ví dụ: new DateUtils()).
    // không cho tạo instance
    private DateUtils() {}

    // Chuyển LocalDate (ví dụ: 2026-10-07) thành dạng chuỗi dễ đọc "07/10/2026".
    public static String formatDate(LocalDate date){
        return date == null ? null : date.format(DATE_FORMATTER);
    }

    // Chuyển LocalDate thành LocalDateTime tại thời điểm bắt đầu trong ngày (00:00:00).
    // Ví dụ: Nếu bạn truyền vào 2026-10-07, hàm trả về 2026-10-07T00:00:00
    public static LocalDateTime startOfDay(LocalDate date){
        return date == null ? null : date.atStartOfDay();
    }

    /** Dùng cho điều kiện "< dateTo" để lấy trọn ngày cuối */
    public static LocalDateTime startOfNextDay(LocalDate date){
        return date == null ? null : date.plusDays(1).atStartOfDay();
    }


}
