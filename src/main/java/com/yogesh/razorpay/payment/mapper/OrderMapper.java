package com.yogesh.razorpay.payment.mapper;

import com.yogesh.razorpay.payment.dto.response.OrderResponse;
import com.yogesh.razorpay.payment.entity.OrderRecord;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {

    OrderResponse toResponse(OrderRecord order);
}
