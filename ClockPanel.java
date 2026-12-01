import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;
import java.awt.geom.Line2D; 
import java.time.LocalTime;

    public class ClockPanel extends JPanel {
        
        private int centerX;
        private int centerY;
        private int radius;

        private double lastScaleX = 1.0;
        private double lastScaleY = 1.0;

        

        private BufferedImage clockFaceImage;

        public ClockPanel() {

            setBackground(Color.DARK_GRAY);
            setPreferredSize(new Dimension(1200, 1200));

            Timer timer = new javax.swing.Timer(16, e -> repaint());
            timer.start();


        }

        private void createClockFaceImage(double scaleX, double scaleY) {
            int imgWidth = (int) Math.ceil(getWidth() * scaleX);
            int imgHeight = (int) Math.ceil(getHeight() * scaleY);

            clockFaceImage = new BufferedImage(
                imgWidth,
                imgHeight,
                BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g2 = clockFaceImage.createGraphics();

            // Scale the drawing commands to match the high-DPI buffer
            // I didnt even think high dpi would be bad here
            g2.scale(scaleX, scaleY);

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            drawClockFace(g2);
            drawMarkers(g2);
            drawPivot(g2);

            g2.dispose();
        }

        

        private void drawClockFace(Graphics2D g2)
        {
            g2.setColor(Color.BLACK);
            // x, y, wdith, height
            

            int x = centerX - radius;
            int y = centerY - radius;

            g2.fillOval(x, y, radius * 2, radius * 2);
        }

        private void drawMarkers(Graphics2D g2)
        {

            int outerRadius = radius - 10;
            int innerRadius = radius - 25;

            g2.setColor(Color.WHITE);
            for(int i = 0; i < 60; i++)
            {
                double angle = Math.toRadians(i * 6);
                
                 if (i % 5 == 0) {
                    innerRadius = radius - 30;
                    g2.setStroke(new BasicStroke(3));
                }
                else {
                    innerRadius = radius - 20;
                    g2.setStroke(new BasicStroke(1));
                }

                double x1 = centerX + outerRadius * Math.sin(angle);
                double y1 = centerY - outerRadius * Math.cos(angle);

                double x2 = centerX + innerRadius * Math.sin(angle);
                double y2 = centerY - innerRadius * Math.cos(angle);

                g2.draw(new Line2D.Double(x1, y1, x2, y2));
            }
        }

        private void drawPivot(Graphics2D g2)
        {
            g2.setColor(Color.DARK_GRAY);
            g2.fillOval(centerX - 3, centerY - 3, 6, 6);
        }

        private void drawHands(Graphics2D g2)
        {
            // dynamic animations.

            LocalTime currentTime = LocalTime.now();

            int hours = currentTime.getHour();
            int minutes = currentTime.getMinute();
            int seconds = currentTime.getSecond();
            int nanoseconds = currentTime.getNano();

            double fractionalSecond = seconds + nanoseconds / 1_000_000_000.0;

            double secondAngle = fractionalSecond * 6.0;

            double minuteAngle = (minutes + fractionalSecond / 60.0) * 6.0;

            // ((hrs % 12) + min / 60.0 + fracSec / 3600.0) * 30.0
            double hourAngle = (
                (hours % 12) +
                minutes / 60.0 +
                fractionalSecond / 3600.0
            ) * 30.0;

            double x1, x2, y1, y2;

            // SECOND MODIFICATIONS
            int outerRadius = radius - 50;
            int innerRadius = 25;

            double secondRadian = Math.toRadians(secondAngle);

            x1 = centerX + outerRadius * Math.sin(secondRadian);
            y1 = centerY - outerRadius * Math.cos(secondRadian);

            x2 = centerX + innerRadius * Math.sin(secondRadian);
            y2 = centerY - innerRadius * Math.cos(secondRadian);

            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Color.RED);
            g2.draw(new Line2D.Double(x1, y1, x2, y2));

            //MINUTE MODIFICATIONS
            outerRadius = radius - 75;
            double minuteRadian = Math.toRadians(minuteAngle);

            x1 = centerX + outerRadius * Math.sin(minuteRadian);
            y1 = centerY - outerRadius * Math.cos(minuteRadian);

            x2 = centerX + innerRadius * Math.sin(minuteRadian);
            y2 = centerY - innerRadius * Math.cos(minuteRadian);

            g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Color.BLUE);
            g2.draw(new Line2D.Double(x1, y1, x2, y2));

            // HOUR MODIFICATIONS
            outerRadius = radius - 100;

            double hourRadian = Math.toRadians(hourAngle);

            x1 = centerX + outerRadius * Math.sin(hourRadian);
            y1 = centerY - outerRadius * Math.cos(hourRadian);

            x2 = centerX + innerRadius * Math.sin(hourRadian);
            y2 = centerY - innerRadius * Math.cos(hourRadian);

            g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Color.WHITE);
            g2.draw(new Line2D.Double(x1, y1, x2, y2));

        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Get the current display DPI scaling (e.g., 1.25, 1.5, or 2.0)
            AffineTransform tx = g2.getTransform();
            double scaleX = tx.getScaleX();
            double scaleY = tx.getScaleY();

            centerX = getWidth() / 2;
            centerY = getHeight() / 2;
            radius = Math.min(getWidth(), getHeight()) / 2 - 30;

            int expectedW = (int) Math.ceil(getWidth() * scaleX);
            int expectedH = (int) Math.ceil(getHeight() * scaleY);

            if (clockFaceImage == null ||
                clockFaceImage.getWidth() != expectedW ||
                clockFaceImage.getHeight() != expectedH ||
                scaleX != lastScaleX || scaleY != lastScaleY) {

                lastScaleX = scaleX;
                lastScaleY = scaleY;
                createClockFaceImage(scaleX, scaleY);
            }

            g2.drawImage(clockFaceImage, 0, 0, getWidth(), getHeight(), null);
            
            drawHands(g2);
            }
        }
