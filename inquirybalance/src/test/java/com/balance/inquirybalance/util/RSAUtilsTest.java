package com.balance.inquirybalance.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;

class RSAUtilsTest {

    private static final String PKCS1_PRIVATE_KEY = "MIICWwIBAAKBgG6dX/L+8kyXnmaD6bzJ7i0GqoTbVHPhoLRfkq+WVH7t5WGw2BZRnETgmZ7Ro9JOj386QLEluii/UJcXVNDc3dRrVVE6kmgE0fiJn/ZvxOFiJHuKaWZu28ArA1aR/Wq+4njVT/zOdYwGdBZYqsf7lvRPs7XSNd7uU2PBXQFq+AXzAgMBAAECgYANXFz2kOzba4TqhQx6jTmDnsaB/awZwysSHmktZE8Ydcu7HQ08xObHOwnTMSdEg9C5YWPnAdOWkGU/msXX5JW2pNt14Ahfy++EVNf3RGSguZRIIA06BDMsL4Md4TlcIZYsqc+30IlKO3jr0Wm7UPHZ/gvVIJ8mdhVCh8PI6npgwQJBANX8trHtPzu2vLG518R7VewldhlthsokyRFIRvOaLrnhtP8py+zjkHx8lHF8t6DwQdQLDgQtF10NdcEfu/rkj/sCQQCEVQXJxNuMdaWEdAWw+4Ft0GWsUMuL+AUdHdiARZFM+yE7z/xafAgP4UfgA96YDv6Mi7S52G3h31QpK8kuQWhpAkEAstkH/UgUPJ1rsoNoUkDfPILG5VPEf3klUDt/iaTI/vUlaMqPNUuxfEpHa17YvztvWYFv0o+5Yj2YuLQEUhrsNwJALDG06CiNZgBYUb7ps6ybEhCaFA07nTgshQfVqSkSmJH6DF6umY14p80F0wOX0FKZolh59+MW92s9US6lVoRTmQJATaavYHpIw83cY6fHworLzQxi/eAaBrUmdz+5H2Tps0hXUlUgFQG7fMQgfsuUp3l8ZTAeH4Ra/Gl2YiCdH0AmGA==";

    @Test
    void signSupportsPkcs1PrivateKey() {
        String signature = assertDoesNotThrow(() ->
                RSAUtils.sign("clientId|2026-07-20T16:00:00+07:00", PKCS1_PRIVATE_KEY, "SHA256withRSA"));

        assertFalse(signature.isBlank());
    }
}
