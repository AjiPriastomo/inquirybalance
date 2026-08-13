package com.balance.inquirybalance.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class RSAUtils extends RSAHelper{

    private static Logger logger = LoggerFactory.getLogger(RSAUtils.class);

    public static final String KEY_ALGORITHM = "RSA";
    public static final String KEY_ALGORITHM_DETAIL = "RSA/ECB/PKCS1Padding";
    public static final String SIGNATURE_ALGORITHM = "MD5withRSA";//SHA1WithRSA 或者 MD5withRSA

    public static final String SIGNATURE_ALGORITHM_SHA1WITHRSA = "SHA1WithRSA";//SHA1WithRSA 或者 MD5withRSA

    public static final String PUBLIC_KEY = "RSAPublicKey";
    public static final String PRIVATE_KEY = "RSAPrivateKey";

    private static final int MAX_ENCRYPT_BLOCK = 117;  //RSA加密明文最大长度117字节

    private static final int MAX_DECRYPT_BLOCK = 256;  //解密要求密文最大长度为256字节

    /**
     * 用私钥对信息生成数字签名
     *
     * @param data       加密数据
     * @param privateKey 私钥
     * @return
     * @throws Exception
     */
    public static String sign(byte[] data, String privateKey, String signatureAlgorithm) throws Exception {
        return encryptBASE64(sign2byte(data, privateKey, signatureAlgorithm));
    }

    public static String sign(String content, String privateKey) throws Exception {

        PrivateKey priKey = generatePrivateKey(decodePrivateKey(privateKey));

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(priKey);
        signature.update(content.getBytes(StandardCharsets.UTF_8));
        byte[] signedBytes = signature.sign();

        return Base64.getEncoder().encodeToString(signedBytes);
    }

    public static String sign(String content,
                              String privateKey,
                              String signatureAlgorithm) {

        try {

            byte[] keyBytes = decodePrivateKey(privateKey);
            PrivateKey priKey = generatePrivateKey(keyBytes);

            Signature signature = Signature.getInstance(signatureAlgorithm);
            signature.initSign(priKey);
            signature.update(content.getBytes(StandardCharsets.UTF_8));
            byte[] signed = signature.sign();

            return Base64.getEncoder().encodeToString(signed);

        } catch (IllegalArgumentException
                 | NoSuchAlgorithmException
                 | InvalidKeySpecException
                 | InvalidKeyException
                 | SignatureException e) {

            throw new RuntimeException("Encryption Failed: " + e.getMessage(), e);
        }
    }

    private static byte[] decodePrivateKey(String privateKey) {
        String normalizedKey = privateKey
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN RSA PRIVATE KEY-----", "")
                .replace("-----END RSA PRIVATE KEY-----", "")
                .replaceAll("\\s", "");

        return Base64.getDecoder().decode(normalizedKey);
    }

    private static PrivateKey generatePrivateKey(byte[] keyBytes)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        try {
            return keyFactory.generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
        } catch (InvalidKeySpecException e) {
            return keyFactory.generatePrivate(new PKCS8EncodedKeySpec(wrapPkcs1PrivateKey(keyBytes)));
        }
    }

    private static byte[] wrapPkcs1PrivateKey(byte[] pkcs1KeyBytes) {
        byte[] version = new byte[]{0x02, 0x01, 0x00};
        byte[] rsaAlgorithmIdentifier = new byte[]{
                0x30, 0x0d,
                0x06, 0x09,
                0x2a, (byte) 0x86, 0x48, (byte) 0x86, (byte) 0xf7, 0x0d, 0x01, 0x01, 0x01,
                0x05, 0x00
        };
        byte[] privateKey = derEncode(0x04, pkcs1KeyBytes);

        byte[] pkcs8Content = new byte[version.length + rsaAlgorithmIdentifier.length + privateKey.length];
        System.arraycopy(version, 0, pkcs8Content, 0, version.length);
        System.arraycopy(rsaAlgorithmIdentifier, 0, pkcs8Content, version.length, rsaAlgorithmIdentifier.length);
        System.arraycopy(privateKey, 0, pkcs8Content, version.length + rsaAlgorithmIdentifier.length, privateKey.length);

        return derEncode(0x30, pkcs8Content);
    }

    private static byte[] derEncode(int tag, byte[] content) {
        byte[] length = derLength(content.length);
        byte[] result = new byte[1 + length.length + content.length];
        result[0] = (byte) tag;
        System.arraycopy(length, 0, result, 1, length.length);
        System.arraycopy(content, 0, result, 1 + length.length, content.length);
        return result;
    }

    private static byte[] derLength(int length) {
        if (length < 128) {
            return new byte[]{(byte) length};
        }

        int numberOfBytes = 0;
        int value = length;
        while (value > 0) {
            numberOfBytes++;
            value >>= 8;
        }

        byte[] encoded = new byte[1 + numberOfBytes];
        encoded[0] = (byte) (0x80 | numberOfBytes);
        for (int i = numberOfBytes; i > 0; i--) {
            encoded[i] = (byte) (length & 0xff);
            length >>= 8;
        }
        return encoded;
    }

    public static byte[] sign2byte(byte[] data, String privateKey, String signatureAlgorithm) throws Exception {

        byte[] keyBytes = decryptBASE64(privateKey);
        PrivateKey priKey = generatePrivateKey(keyBytes);

        Signature signature = Signature.getInstance(signatureAlgorithm);
        signature.initSign(priKey);
        signature.update(data);
        return signature.sign();
    }

    public static String sign(byte[] data, String privateKey) throws Exception {
        return sign(data, privateKey, SIGNATURE_ALGORITHM);
    }

    public static byte[] sign2byte(byte[] data, String privateKey) throws Exception {
        return sign2byte(data, privateKey, SIGNATURE_ALGORITHM);
    }

    public static boolean verify(byte[] data, String publicKey, String sign) throws Exception {
        return verify(data, publicKey, sign, SIGNATURE_ALGORITHM);
    }

    public static boolean verify(byte[] data, String publicKey, String sign, String signatureAlgorithm) throws Exception {
        return verify(data, publicKey, decryptBASE64(sign), signatureAlgorithm);
    }


    public static boolean verify(byte[] data, String publicKey, byte[] sign, String signatureAlgorithm) throws Exception {

        // 解密由base64编码的公钥
        byte[] keyBytes = decryptBASE64(publicKey);

        // 构造X509EncodedKeySpec对象
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);

        // KEY_ALGORITHM 指定的加密算法
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);

        // 取公钥匙对象
        PublicKey pubKey = keyFactory.generatePublic(keySpec);

        Signature signature = Signature.getInstance(signatureAlgorithm);
        signature.initVerify(pubKey);
        signature.update(data);
        // 验证签名是否正常
        return signature.verify(sign);
    }

    public static boolean verify(String content, String sign, String publicKey)
            throws Exception {

        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        byte[] encodedKey = Base64.getDecoder().decode(publicKey);
        PublicKey pubKey = keyFactory.generatePublic(
                new X509EncodedKeySpec(encodedKey));

        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM_SHA1WITHRSA);
        signature.initVerify(pubKey);
        signature.update(content.getBytes(StandardCharsets.UTF_8));

        byte[] signBytes = Base64.getDecoder().decode(sign);

        return signature.verify(signBytes);
    }

    public static boolean verify(String content,
                                 String sign,
                                 String publicKey,
                                 String signatureAlgorithm) {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
            byte[] encodedKey = Base64.getDecoder().decode(publicKey);
            PublicKey pubKey = keyFactory.generatePublic(
                    new X509EncodedKeySpec(encodedKey));

            Signature signature = Signature.getInstance(signatureAlgorithm);
            signature.initVerify(pubKey);
            signature.update(content.getBytes(StandardCharsets.UTF_8));

            return signature.verify(Base64.getDecoder().decode(sign));
        } catch (Exception e) {
            throw new RuntimeException("Signature verification failed.", e);
        }
    }

    /**
     * 解密<br>
     * 用私钥解密
     *
     * @param data
     * @param key
     * @return
     * @throws Exception
     */
    public static byte[] decryptByPrivateKey(byte[] data, String key)
            throws Exception {
        return decryptByPrivateKey(data, key, MAX_DECRYPT_BLOCK);
    }

    /**
     * 解密<br>
     * 用私钥解密
     *
     * @param data
     * @param key
     * @return
     * @throws Exception
     */
    public static byte[] decryptByPrivateKey(byte[] data, String key, int max_decrypt_block)
            throws Exception {
        // 对密钥解密
        byte[] keyBytes = decryptBASE64(key);

        // 取得私钥
        Key privateKey = generatePrivateKey(keyBytes);

        // 对数据解密
        Cipher cipher = Cipher.getInstance(KEY_ALGORITHM_DETAIL);
        cipher.init(Cipher.DECRYPT_MODE, privateKey);

        int inputLen = data.length;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int offSet = 0;
        byte[] cache;
        int i = 0;
        while (inputLen - offSet > 0) {
            if (inputLen - offSet > max_decrypt_block) {
                cache = cipher.doFinal(data, offSet, max_decrypt_block);
            } else {
                cache = cipher.doFinal(data, offSet, inputLen - offSet);
            }
            out.write(cache, 0, cache.length);
            i++;
            offSet = i * max_decrypt_block;
        }
        byte[] decryptedData = out.toByteArray();
        out.close();
        return decryptedData;
    }

    /**
     * 解密<br>
     * 用公钥解密
     *
     * @param data
     * @param key
     * @return
     * @throws Exception
     */
    public static byte[] decryptByPublicKey(byte[] data, String key)
            throws Exception {
        // 对密钥解密
        byte[] keyBytes = decryptBASE64(key);

        // 取得公钥
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        Key publicKey = keyFactory.generatePublic(x509KeySpec);

        // 对数据解密
        Cipher cipher = Cipher.getInstance(KEY_ALGORITHM_DETAIL);
        cipher.init(Cipher.DECRYPT_MODE, publicKey);

        return cipher.doFinal(data);
    }

    /**
     * 加密<br>
     * 用公钥加密
     *
     * @param data
     * @param key
     * @return
     * @throws Exception
     */
    public static byte[] encryptByPublicKey(byte[] data, String key) throws Exception {
        return encryptByPublicKey(data, key, MAX_ENCRYPT_BLOCK);
    }

    /**
     * 加密<br>
     * 用公钥加密
     *
     * @param data
     * @param key
     * @return
     * @throws Exception
     */
    public static byte[] encryptByPublicKey(byte[] data, String key, int max_encrypt_block)
            throws Exception {
        // 对公钥解密
        byte[] keyBytes = decryptBASE64(key);

        // 取得公钥
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        Key publicKey = keyFactory.generatePublic(x509KeySpec);

        // 对数据加密
        Cipher cipher = Cipher.getInstance(KEY_ALGORITHM_DETAIL);
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);

        int inputLen = data.length;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int offSet = 0;
        byte[] cache;
        int i = 0;
        while (inputLen - offSet > 0) {
            if (inputLen - offSet > max_encrypt_block) {
                cache = cipher.doFinal(data, offSet, max_encrypt_block);
            } else {
                cache = cipher.doFinal(data, offSet, inputLen - offSet);
            }
            out.write(cache, 0, cache.length);
            i++;
            offSet = i * max_encrypt_block;
        }
        byte[] encryptedData = out.toByteArray();
        out.close();
        return encryptedData;
    }


    /**
     * 加密<br>
     * 用私钥加密
     *
     * @param data
     * @param key
     * @return
     * @throws Exception
     */
    public static byte[] encryptByPrivateKey(byte[] data, String key)
            throws Exception {
        // 对密钥解密
        byte[] keyBytes = decryptBASE64(key);

        // 取得私钥
        Key privateKey = generatePrivateKey(keyBytes);

        // 对数据加密
        Cipher cipher = Cipher.getInstance(KEY_ALGORITHM_DETAIL);
        cipher.init(Cipher.ENCRYPT_MODE, privateKey);

        return cipher.doFinal(data);
    }

    /**
     * 取得密钥信息
     *
     * @param key
     * @return
     * @throws Exception
     */
    public static String getKeyString(Key key) throws Exception {
        return encryptBASE64(key.getEncoded());
    }

    /**
     * 初始化密钥
     *
     * @return
     * @throws Exception
     */
    public static String[] initKey() throws Exception {
        return initKey(2048);
    }

    /**
     * 初始化密钥
     *
     * @return
     * @throws Exception
     */
    public static String[] initKey(Integer keySize) throws Exception {
        KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance(KEY_ALGORITHM);
        keyPairGen.initialize(keySize);
        KeyPair keyPair = keyPairGen.generateKeyPair();
        // 公钥
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        // 私钥
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        return new String[]{getKeyString(privateKey).replaceAll("\r\n", ""), getKeyString(publicKey).replaceAll("\r\n", "")};
    }

    public static void main(String[] args) {
        try {
            // Generate RSA Key Pair
            String[] keyInfo = RSAUtils.initKey(1024);

            String privateKey = keyInfo[0];
            String publicKey = keyInfo[1];

            System.out.println("Public Key Length : " + publicKey.length());
            System.out.println("Public Key :");
            System.out.println(publicKey);

            System.out.println();

            System.out.println("Private Key Length : " + privateKey.length());
            System.out.println("Private Key :");
            System.out.println(privateKey);

            System.out.println("********************************");

            String plainText = "网银在线";

            System.out.println("Plain Text : " + plainText);

            System.out.println("********************************");

            byte[] encrypted = RSAUtils.encryptByPublicKey(
                    plainText.getBytes(StandardCharsets.UTF_8),
                    publicKey);

            String encryptedBase64 =
                    Base64.getEncoder().encodeToString(encrypted);

            System.out.println("Encrypted :");
            System.out.println(encryptedBase64);

            System.out.println("********************************");

            byte[] decrypted =
                    RSAUtils.decryptByPrivateKey(encrypted, privateKey);

            System.out.println("Decrypted :");
            System.out.println(new String(decrypted, StandardCharsets.UTF_8));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
