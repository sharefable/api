package com.sharefable.api.transport.resp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sharefable.api.common.Utils;
import com.sharefable.api.entity.Subscription;
import com.sharefable.api.transport.GenerateTSDef;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationTargetException;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@Slf4j
@GenerateTSDef
@SuperBuilder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RespSubscription extends ResponseBase {
    private String chosenPaymentPlan;
    private String chosenPaymentDuration;
    private String preferredPaymentPlan;
    private String preferredPaymentDuration;
    private Boolean isInTrial;
    private Integer trialStartedOn;
    private Integer trialEndsOn;
    private Integer pendingInvoices;
    private Integer nextBillingAt;


    public static RespSubscription from(Subscription subs) {
        try {
            return (RespSubscription) Utils.fromEntityToTransportObject(subs);
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException |
                 InvocationTargetException e) {
            log.error("Can't convert entity to transport object. Error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
