package com.test.bigevent.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Md5Util {
    protected static char hexDigits[] = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f' };
    protected static MessageDigest messagedigest = null;

    static {
        try {
            messagedigest = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException nsaex) {
            System.err.println(Md5Util.class.getName() + "初始化失败，MessageDigest不支持MD5。");
            nsaex.printStackTrace();
        }
    }

    /**
     * 生成字符串的md5校验值
     * @param s 字符串
     * @return 校验值
     */
    public static String getMD5String(String s) {
        return getMD5String(s.getBytes());
    }

    /**
     * 生成字节数组的md5校验值
     * @param bytes 字节数组
     * @return 校验值
     */
    public static String getMD5String(byte[] bytes) {
        messagedigest.update(bytes);
        byte[] digest = messagedigest.digest();
        return bufferToHex(digest);
    }

    /**
     * 将字节数组转换为十六进制字符串
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    private static String bufferToHex(byte[] bytes) {
        return bufferToHex(bytes, 0, bytes.length);
    }

    /**
     * 将字节数组中指定范围的字节转换为十六进制字符串
     * @param bytes 字节数组
     * @param m 起始位置
     * @param n 长度
     * @return 十六进制字符串
     */
    private static String bufferToHex(byte[] bytes, int m, int n) {
        StringBuffer stringbuffer = new StringBuffer(2 * n);
        int k = m + n;
        for (int i = m; i < k; i++) {
            appendHexPair(bytes[i], stringbuffer);
        }
        return stringbuffer.toString();
    }

    /**
     * 将一个字节转换为十六进制，并添加到StringBuffer中
     * @param bt 字节
     * @param stringbuffer StringBuffer对象
     */
    private static void appendHexPair(byte bt, StringBuffer stringbuffer) {
        // 取字节中高4位的数字转换, >>> 为逻辑右移，将符号位一起右移
        char c0 = hexDigits[(bt & 0xf0) >> 4];
        // 取字节中低4位的数字转换
        char c1 = hexDigits[bt & 0x0f];
        stringbuffer.append(c0);
        stringbuffer.append(c1);
    }

    public static void main(String[] args) {
        // 测试示例
        System.out.println(Md5Util.getMD5String("test"));
        System.out.println(Md5Util.getMD5String("231046"));
    }
}