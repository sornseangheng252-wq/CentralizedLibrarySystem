package view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

public class ImageAvatar extends JComponent {
    private Icon icon;
    private final int borderSize = 3; 
    private final Color borderColor = new Color(52, 152, 219); // ពណ៌ខៀវ Modern Blue

    public Icon getIcon() { return icon; }
    public void setIcon(Icon icon) { this.icon = icon; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        if (icon != null) {
            int width = getWidth();
            int height = getHeight();
            int diameter = Math.min(width, height);
            int x = (width - diameter) / 2;
            int y = (height - diameter) / 2;
            
            // 1. បង្កើត Mask រង្វង់មូល
            BufferedImage mask = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = mask.createGraphics(); // ប្រើជាមួយ BufferedImage គឺត្រឹមត្រូវ
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.fill(new Ellipse2D.Double(x, y, diameter, diameter));
            g2d.dispose();

            // 2. បញ្ចូលរូបភាពដើមទៅក្នុង BufferedImage
            BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            icon.paintIcon(this, g2, x, y);
            
            // 3. កាត់រូបភាពឱ្យរង្វង់មូលតាម Mask
            g2.setComposite(AlphaComposite.DstIn);
            g2.drawImage(mask, 0, 0, null);
            g2.dispose();

            // 4. គូសបន្ទាត់រង្វង់មូល និងរូបភាព Avatar ចូលទៅក្នុង UI 
            // 🌟 បានកែពី g.createGraphics() មកជា g.create() ដើម្បីបំបាត់ Error
            Graphics2D g3 = (Graphics2D) g.create(); 
            g3.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (borderSize > 0) {
                g3.setColor(borderColor);
                g3.fill(new Ellipse2D.Double(x, y, diameter, diameter));
                g3.setComposite(AlphaComposite.SrcOver);
                g3.drawImage(img, borderSize, borderSize, width - borderSize * 2, height - borderSize * 2, null);
            } else {
                g3.drawImage(img, 0, 0, null);
            }
            g3.dispose();
        }
        super.paintComponent(g);
    }
}