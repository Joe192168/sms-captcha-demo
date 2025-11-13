package com.sms.captcha.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Random;

public class ChineseCaptchaGenerator {
    
    // 常用汉字库（约500个常用汉字）
    private static final String CHINESE_CHARS = "的一是在不了有和人这中大为上个国我以要他时来用们生到作地于出就分对成会可主发年动同工也能下过子说产种面而方后多定行学法所民得经十三之进着等部度家电力里如水化高自二理起小物现实加量都两体制机当使点从业本去把性好应开它合还因由其些然前外天政四日那社义事平形相全表间样与关各重新线内数正心反你明看原又么利比或但质气第向道命此变条只没结解问意建月公无系军很情者最立代想已通并提直题党程展五果料象员革位入常文总次品式活设及管特件长求老头基资边流路级少图山统接知较将组见计别她手角期根论运农指几九区强放决西被干做必战先回则任取据处队南给色光门即保治北造百规热领七海口东导器压志世金增争济阶油思术极交受联什认六共权收证改清己美再采转更单风切打白教速花带安场身车例真务具万每目至达走积示议声报斗完类八离华名确才科张信马节话米整空元况今集温传土许步群广石记需段研界拉林律叫且究观越织装影算低持音众书布复容儿须际商非验连断深难近矿千周委素技备半办青省列习响约支般史感劳便团往酸历市克何除消构府称太准精值号率族维划选标写存候毛亲快效斯院查江型眼王按格养易置派层片始却专状育厂京识适属圆包火住调满县局照参红细引听该铁价严";
    
    private static final Random random = new Random();
    
    public static CaptchaResult generate(int width, int height, int codeLength, int fontSize) {
        // 创建图像缓冲区
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        
        // 设置抗锯齿
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // 设置背景色（浅色背景）
        g.setColor(getRandomLightColor());
        g.fillRect(0, 0, width, height);
        
        // 绘制干扰线
        drawInterferenceLines(g, width, height);
        
        // 生成随机汉字验证码
        String captchaCode = generateRandomChinese(codeLength);
        
        // 绘制验证码汉字
        drawChineseCharacters(g, captchaCode, width, height, fontSize);
        
        // 绘制干扰点
        drawInterferenceDots(g, width, height);
        
        g.dispose();
        
        // 转换为Base64
        String base64Image = imageToBase64(image);
        
        return new CaptchaResult(captchaCode, base64Image);
    }
    
    private static String generateRandomChinese(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int index = random.nextInt(CHINESE_CHARS.length());
            sb.append(CHINESE_CHARS.charAt(index));
        }
        return sb.toString();
    }
    
    private static Color getRandomLightColor() {
        // 生成浅色背景
        int r = 240 + random.nextInt(16);
        int g = 240 + random.nextInt(16);
        int b = 240 + random.nextInt(16);
        return new Color(r, g, b);
    }
    
    private static Color getRandomDarkColor() {
        // 生成深色文字
        int r = random.nextInt(100);
        int g = random.nextInt(100);
        int b = random.nextInt(100);
        return new Color(r, g, b);
    }
    
    private static void drawInterferenceLines(Graphics2D g, int width, int height) {
        g.setColor(Color.GRAY);
        for (int i = 0; i < 5; i++) {
            int x1 = random.nextInt(width);
            int y1 = random.nextInt(height);
            int x2 = random.nextInt(width);
            int y2 = random.nextInt(height);
            
            // 设置线条粗细
            g.setStroke(new BasicStroke(1.5f));
            g.drawLine(x1, y1, x2, y2);
        }
    }
    
    private static void drawInterferenceDots(Graphics2D g, int width, int height) {
        for (int i = 0; i < 100; i++) {
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            g.setColor(new Color(
                random.nextInt(200),
                random.nextInt(200),
                random.nextInt(200)
            ));
            g.drawLine(x, y, x, y);
        }
    }
    
    private static void drawChineseCharacters(Graphics2D g, String code, int width, int height, int fontSize) {
        // 设置字体（使用系统支持的中文字体）
        String[] fontNames = {
            "SimSun", "Microsoft YaHei", "SimHei", "KaiTi", "FangSong"
        };
        String fontName = fontNames[random.nextInt(fontNames.length)];
        Font font = new Font(fontName, Font.BOLD, fontSize);
        g.setFont(font);
        
        int charWidth = width / code.length();
        for (int i = 0; i < code.length(); i++) {
            // 随机颜色
            g.setColor(getRandomDarkColor());
            
            // 随机旋转角度（-15到15度）
            double angle = Math.toRadians(random.nextInt(30) - 15);
            g.rotate(angle, charWidth * i + charWidth / 2, height / 2);
            
            // 绘制汉字
            String ch = String.valueOf(code.charAt(i));
            FontMetrics fm = g.getFontMetrics();
            int x = charWidth * i + (charWidth - fm.stringWidth(ch)) / 2;
            int y = height / 2 + fm.getAscent() / 2 - 5;
            
            g.drawString(ch, x, y);
            
            // 旋转回来
            g.rotate(-angle, charWidth * i + charWidth / 2, height / 2);
        }
    }
    
    private static String imageToBase64(BufferedImage image) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "JPEG", baos);
            byte[] bytes = baos.toByteArray();
            return "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            throw new RuntimeException("生成验证码失败", e);
        }
    }
    
    public static class CaptchaResult {
        private final String code;
        private final String base64Image;
        
        public CaptchaResult(String code, String base64Image) {
            this.code = code;
            this.base64Image = base64Image;
        }
        
        public String getCode() { return code; }
        public String getBase64Image() { return base64Image; }
    }
}