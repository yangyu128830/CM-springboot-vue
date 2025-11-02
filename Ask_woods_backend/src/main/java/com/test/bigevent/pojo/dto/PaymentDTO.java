package com.test.bigevent.pojo.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 费用数据传输对象
 * 用于前端与后端的数据传输，包含结构化地址字段
 */
@Data
public class PaymentDTO {

    private Long id;
    private String paymentId;
    private String userId;
    private String username;

    // 结构化地址字段
    private AddressDTO address;

    private String category;
    private BigDecimal amount;
    private String status;
    private Date dueDate;
    private String description;
    private String paymentMethod;
    private String invoiceNumber;

    /**
     * 地址信息内部类
     */
    @Data
    public static class AddressDTO {
        private String unit;     // 单元
        private String building; // 栋
        private String floor;    // 楼
        private String room;     // 房间号

        /**
         * 判断地址是否为空
         */
        public boolean isEmpty() {
            return (unit == null || unit.trim().isEmpty()) &&
                   (building == null || building.trim().isEmpty()) &&
                   (floor == null || floor.trim().isEmpty()) &&
                   (room == null || room.trim().isEmpty());
        }

        /**
         * 格式化地址显示
         */
        public String format() {
            if (isEmpty()) {
                return "未填写";
            }

            StringBuilder sb = new StringBuilder();
            if (unit != null && !unit.trim().isEmpty()) {
                sb.append(unit).append("单元");
            }
            if (building != null && !building.trim().isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(building).append("栋");
            }
            if (floor != null && !floor.trim().isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(floor).append("楼");
            }
            if (room != null && !room.trim().isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(room).append("号");
            }

            return sb.toString();
        }
    }

    /**
     * 从Payment实体转换到DTO
     */
    public static PaymentDTO fromEntity(com.test.bigevent.pojo.entity.Payment payment) {
        if (payment == null) {
            return null;
        }

        PaymentDTO dto = new PaymentDTO();
        dto.setId(payment.getId());
        dto.setPaymentId(payment.getPaymentId());
        dto.setUserId(payment.getUserId());
        dto.setUsername(payment.getUsername());
        dto.setCategory(payment.getCategory());
        dto.setAmount(payment.getAmount());
        dto.setStatus(payment.getStatus());
        dto.setDueDate(payment.getDueDate());
        dto.setDescription(payment.getDescription());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setInvoiceNumber(payment.getInvoiceNumber());

        // 设置地址信息
        AddressDTO address = new AddressDTO();
        address.setUnit(payment.getAddressUnit());
        address.setBuilding(payment.getAddressBuilding());
        address.setFloor(payment.getAddressFloor());
        address.setRoom(payment.getAddressRoom());
        dto.setAddress(address);

        return dto;
    }

    /**
     * 从DTO转换到Payment实体
     */
    public com.test.bigevent.pojo.entity.Payment toEntity() {
        com.test.bigevent.pojo.entity.Payment payment = new com.test.bigevent.pojo.entity.Payment();

        // 对于创建新记录，不设置ID，让数据库自动生成
        // 对于更新记录，才设置ID
        if (this.getId() != null) {
            payment.setId(this.getId());
        }

        payment.setPaymentId(this.getPaymentId());
        payment.setUserId(this.getUserId());
        payment.setUsername(this.getUsername());
        payment.setCategory(this.getCategory());
        payment.setAmount(this.getAmount());
        payment.setStatus(this.getStatus());
        payment.setDueDate(this.getDueDate());
        payment.setDescription(this.getDescription());
        payment.setPaymentMethod(this.getPaymentMethod());
        payment.setInvoiceNumber(this.getInvoiceNumber());

        // 设置地址信息
        if (this.getAddress() != null) {
            payment.setAddressUnit(this.getAddress().getUnit());
            payment.setAddressBuilding(this.getAddress().getBuilding());
            payment.setAddressFloor(this.getAddress().getFloor());
            payment.setAddressRoom(this.getAddress().getRoom());
        }

        return payment;
    }

    /**
     * 格式化地址显示
     */
    public String getFormattedAddress() {
        return address != null ? address.format() : "未填写";
    }
}
