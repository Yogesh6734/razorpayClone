package com.yogesh.razorpay.operations.entity;

import com.yogesh.razorpay.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.type.internal.UserTypeJavaTypeWrapper;

@Entity
@Table(name = "settlement_payment")
public class SettlementPayment extends BaseEntity {

    @EmbeddedId
    private SettlementPaymentId settlementPaymentId;

    @MapsId("settlementId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "settlement_id", nullable = false)
    private Settlement settlement;
}
