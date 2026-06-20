package com.yogesh.razorpay.operations.entity;

import jakarta.persistence.*;
import org.hibernate.type.internal.UserTypeJavaTypeWrapper;

@Entity
@Table(name = "settlement_payment")
public class SettlementPayment {

    @EmbeddedId
    private SettlementPaymentId settlementPaymentId;

    @MapsId("settlementId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "settlement_id", nullable = false)
    private Settlement settlement;
}
