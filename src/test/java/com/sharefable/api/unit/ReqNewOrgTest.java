package com.sharefable.api.unit;

import com.sharefable.api.e2e.TestWithRunnerAndSetup;
import com.sharefable.api.transport.ObjectValidationResult;
import com.sharefable.api.transport.ReqNewOrg;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ReqNewOrgTest extends TestWithRunnerAndSetup {
    @Test
    void testRequestOfNewOrgWithOrgName() {
        ReqNewOrg newOrg = new ReqNewOrg("google", null);

        ObjectValidationResult validate = newOrg.validate();

        Assertions.assertTrue(validate.isValid());
    }

    @Test
    void testRequestOfNewOrgWithoutOrgName() {
        ReqNewOrg newOrg = new ReqNewOrg(" ",null);

        ObjectValidationResult validate = newOrg.validate();

        Assertions.assertEquals("Org name can't be empty", validate.validationMsg().get(0));
        Assertions.assertFalse(validate.isValid());
    }

    @Test
    void testDisplayNameOfNewOrg() {
        ReqNewOrg newOrg = new ReqNewOrg(" google   community ", null);

        ReqNewOrg orgName = newOrg.normalizeDisplayName();

        Assertions.assertEquals("google community", orgName.displayName());
    }
}
