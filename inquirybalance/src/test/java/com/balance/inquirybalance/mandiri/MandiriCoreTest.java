package com.balance.inquirybalance.mandiri;

import com.balance.inquirybalance.channel.mandiri.MandiriCore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.fail;

@SpringBootTest
public class MandiriCoreTest {

    @Autowired
    private MandiriCore core;

    String token;

    @Test
    void token() {
        try {
            token = core.token();
        }catch (Exception e){
            e.printStackTrace();
            fail(e);
        }
    }

    @Test
    void balanceInquiry() {
        try {
            token = core.balanceInquiry("eyJraWQiOiJzc29zIiwiYWxnIjoiUlM1MTIifQ.eyJzdWIiOiJzeXM6ZGVmYXVsdEFwcGxpY2F0aW9uIiwiYXVkIjpbInN5czpkZWZhdWx0QXBwbGljYXRpb24iLCJhdWQiXSwiY2xpZW50SWQiOiIxZjEzMWY0Ni1lMThhLTQxOTYtYmIwMy02OTJmNzliYjk4NDkiLCJzaWduIjoiWC1QQVJUTkVSLUlEIiwiaXNzIjoiTWFuZGlyaUpXVCIsInBhcnRuZXJJZCI6IlNBTkRCT1giLCJleHAiOjE3ODUxMzM3ODIsImlhdCI6MTc4NTEzMjg4Mn0.ci_ljKwGGRJLFnAey1M_JXygUMnI1I5l1TzcEeJKlLAIPYJkqQ8xghUJ-OAGc9lEiKetr_yT7oCEaHirq6rdfmdRvlZbIG-B4yxQ97jCnYyV3F4GN0IUUxQbJKtc22uypZo1fYMWRmWavF73xrqcbIIwliTUCBjZHchVyfuBv220FIxHpgcsCQyUwDq7W_bY5GMheDsDa4VrkrJaftV6_vhTWJaeEUgUSf5_D5gfP_gjLfyPOu0vNYaRxOP2VLEDo7QI4rFTQU5joG-WQTKvIzNfk6ibQoQ9-3YwdqfhY5MxWH4h-l4Hvf26quTNgXPXcOA9KKakqWxjyofGV81L7A",
                    "");
        }catch (Exception e){
            e.printStackTrace();
            fail(e);
        }
    }

    @Test
    void bankStatement() {
        try {
            token = core.bankStatement("eyJraWQiOiJzc29zIiwiYWxnIjoiUlM1MTIifQ.eyJzdWIiOiJzeXM6ZGVmYXVsdEFwcGxpY2F0aW9uIiwiYXVkIjpbInN5czpkZWZhdWx0QXBwbGljYXRpb24iLCJhdWQiXSwiY2xpZW50SWQiOiIxZjEzMWY0Ni1lMThhLTQxOTYtYmIwMy02OTJmNzliYjk4NDkiLCJzaWduIjoiWC1QQVJUTkVSLUlEIiwiaXNzIjoiTWFuZGlyaUpXVCIsInBhcnRuZXJJZCI6IlNBTkRCT1giLCJleHAiOjE3ODQ4ODgyODYsImlhdCI6MTc4NDg4NzM4Nn0.RKeqBs-64KOF31IFQEMLlWkiteQlNSc7JshaBxPWH7XeYne_ZWBmVtcjnQqluwz0LSg4Sv7Zwu4Vhw_Jh3MWVdajGsp4HpoasubQoDc7uQkt78_AxRp0gJqP2dyulhdYlO8_600ON-g0UWCwfTuHvG_YIxZqTrQ9kwmr6hKUwyeDbb392NpVdhgsNT9caNAghblmG4M6mssTJwpGcte8qGZc_mr3igS07CUM25eFth50DvL1tc1IR1mXc7rnqbLm_XTCPaWvE_cI9LPzJK18aH_QGTFTS267LH5cN3RHscLsK6LcgmfcN0Y21ctL0WVCjpCIiTaIpqVqv4DDYgwS5g",
                    "1150097011284", new Date(), new Date());
        }catch (Exception e){
            e.printStackTrace();
            fail(e);
        }

    }
}
