package com.example.Library_Management_System.mapper;

import com.example.Library_Management_System.dto.response.BorrowOrderDetailResponse;
import com.example.Library_Management_System.dto.response.BorrowOrderResponse;
import com.example.Library_Management_System.domain.entity.BorrowOrder;
import com.example.Library_Management_System.domain.entity.BorrowOrderDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BorrowOrderMapper {

    // trong source lấy dữ liệu từ entity đầu vào
    // trong target là Response được tạo ra
    @Mapping(target = "fullName", ignore = true)  // fullName sẽ được set trong Service hoặc lấy qua JOIN/Projection
    @Mapping(source = "status", target = "orderStatus")
    BorrowOrderResponse toBorrowOrderResponse(BorrowOrder borrowOrder);


    @Mapping(target = "bookTitle", ignore = true) // bookTitle sẽ được gán thủ công hoặc lấy từ Projection nếu cần
    BorrowOrderDetailResponse toBorrowOrderDetailResponse(BorrowOrderDetail borrowOrderDetail);

}
