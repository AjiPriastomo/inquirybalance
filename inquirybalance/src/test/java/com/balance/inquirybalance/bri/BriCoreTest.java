package com.balance.inquirybalance.bri;

import com.balance.inquirybalance.channel.bri.BriCore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.fail;

@SpringBootTest
public class BriCoreTest {

    @Autowired
    private BriCore core;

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
            token = core.balanceInquiry("bEGee3nDzCAFpGnDWG4Q1kN8XSHl",
                    "111231271284153");
        }catch (Exception e){
            e.printStackTrace();
            fail(e);
        }
    }

    @Test
    void bankStatement() {
        try {
            token = core.bankStatement("6BUSLYTGdMTYiKrVFo4woAQdZQCP",
                    "111231271284153", new Date(), new Date());
        }catch (Exception e){
            e.printStackTrace();
            fail(e);
        }

    }
}
