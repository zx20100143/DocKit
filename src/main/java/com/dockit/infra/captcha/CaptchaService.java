package com.dockit.infra.captcha;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.OutputStream;
import java.util.Random;

/**
 * 验证码服务 - 对应 Go AccountController 中的 gocaptcha 集成
 */
@Service
public class CaptchaService {

    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    private static final String SESSION_KEY = "captcha_code";

    public void generate(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String code = generateCode(4);
        request.getSession().setAttribute(SESSION_KEY, code.toLowerCase());

        response.setContentType("image/png");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");

        BufferedImage image = createImage(code);
        OutputStream out = response.getOutputStream();
        ImageIO.write(image, "png", out);
        out.flush();
    }

    public boolean verify(HttpServletRequest request, String inputCode) {
        String sessionCode = (String) request.getSession().getAttribute(SESSION_KEY);
        if (sessionCode == null || inputCode == null) return false;
        return sessionCode.equalsIgnoreCase(inputCode.trim());
    }

    private String generateCode(int len) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) {
            sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    private BufferedImage createImage(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        Font font = new Font("Arial", Font.BOLD, 26);
        g.setFont(font);
        Random random = new Random();

        for (int i = 0; i < code.length(); i++) {
            g.setColor(new Color(random.nextInt(150), random.nextInt(150), random.nextInt(150)));
            g.drawString(String.valueOf(code.charAt(i)), i * 28 + 8, 30);
        }

        // 干扰线
        for (int i = 0; i < 5; i++) {
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            g.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT),
                       random.nextInt(WIDTH), random.nextInt(HEIGHT));
        }

        g.dispose();
        return image;
    }
}
