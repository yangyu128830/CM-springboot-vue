package com.test.bigevent.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.bigevent.pojo.entity.Payment;
import com.test.bigevent.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.math.BigDecimal;
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setUp() {
        // 清空数据库
        paymentRepository.deleteAll();

        // 创建测试数据
        Payment pendingPayment = new Payment();
        pendingPayment.setUserId("test-user-id");
        pendingPayment.setAmount(new BigDecimal(100.00));
        pendingPayment.setStatus("pending");
        pendingPayment.setDescription("物业费");
        pendingPayment.setDueDate(new Date());
        pendingPayment.setCreatedAt(new Date());
        pendingPayment.setUpdatedAt(new Date());
        paymentRepository.save(pendingPayment);

        Payment paidPayment = new Payment();
        paidPayment.setUserId("test-user-id");
        paidPayment.setAmount(new BigDecimal(50.00));
        paidPayment.setStatus("paid");
        paidPayment.setDescription("水费");
        paidPayment.setDueDate(new Date());
        paidPayment.setPaymentDate(new Date());
        paidPayment.setCreatedAt(new Date());
        paidPayment.setUpdatedAt(new Date());
        paymentRepository.save(paidPayment);
    }

    @Test
    @WithMockUser(username = "test-user", password = "password", authorities = "USER")
    public void testGetPendingPayments() throws Exception {
        mockMvc.perform(get("/api/user/payments/pending")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(0))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].status").value("pending"));
    }

    @Test
    @WithMockUser(username = "test-user", password = "password", authorities = "USER")
    public void testGetOverduePayments() throws Exception {
        // 创建一个逾期账单
        Payment overduePayment = new Payment();
        overduePayment.setUserId("test-user-id");
        overduePayment.setAmount(new BigDecimal(75.00));
        overduePayment.setStatus("pending");
        overduePayment.setDescription("电费");
        overduePayment.setDueDate(new Date(System.currentTimeMillis() - 86400000)); // 昨天
        overduePayment.setCreatedAt(new Date());
        overduePayment.setUpdatedAt(new Date());
        paymentRepository.save(overduePayment);

        mockMvc.perform(get("/api/user/payments/overdue")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(0))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].status").value("pending"));
    }

    @Test
    @WithMockUser(username = "test-user", password = "password", authorities = "USER")
    public void testGetPaymentHistory() throws Exception {
        mockMvc.perform(get("/api/user/payments/history")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(0))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].status").value("paid"));
    }

    @Test
    @WithMockUser(username = "test-user", password = "password", authorities = "USER")
    public void testGetPaymentDetail() throws Exception {
        Payment payment = paymentRepository.findAll().get(0);

        mockMvc.perform(get("/api/user/payments/" + payment.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(0))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").value(payment.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.amount").value(payment.getAmount().doubleValue()));
    }

    @Test
    @WithMockUser(username = "test-user", password = "password", authorities = "USER")
    public void testPayBill() throws Exception {
        Payment payment = paymentRepository.findAll().stream()
                .filter(p -> "pending".equals(p.getStatus()))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(put("/api/user/payments/" + payment.getId() + "/pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString("paymentMethod", "alipay")))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(0))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.status").value("paid"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.paymentMethod").value("alipay"));
    }
}