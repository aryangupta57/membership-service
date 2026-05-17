package com.firstclub.membership.strategy;

import com.firstclub.membership.entity.AppUser;
import com.firstclub.membership.entity.TierQualificationRule;

/**
 * Strategy interface for evaluating tier qualification rules.
 */
public interface QualificationStrategy {
    boolean evaluate(AppUser user, TierQualificationRule rule);
    String getRuleTypeCode();
}
