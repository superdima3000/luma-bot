package org.example.imageeditor.service.impl;

import org.example.http.model.ImageModel;
import org.example.http.model.ItemModel;
import org.example.imageeditor.service.ImageService;
import org.example.imageeditor.dto.ImageDto;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ImageServiceImpl implements ImageService {

    @Override
    public List<ImageDto> getMainImages(List<ItemModel> items) {
        return items.stream()
                .map(item -> {
                    Optional<ImageModel> mainImage = item.getImages().stream()
                            .filter(ImageModel::getIsMain)
                            .findFirst();
                    return ImageDto.builder()
                            .fileName(mainImage.map(ImageModel::getImage).orElse(null))
                            .itemName(item.getName())
                            .itemId(item.getId())
                            .itemPrice(item.getPrice())
                            .build();
                })
                .toList();
    }

    @Override
    public List<InputStream> editImages(List<ImageDto> images, Integer current) {
        List<InputStream> result = new ArrayList<>();

        for (int i = 0; i < images.size(); i++) {

            ImageDto dto = images.get(i);
            String indexText = String.valueOf(current + i + 1);
            String nameText = dto.getItemName();
            String priceText = dto.getItemPrice().intValue()+"₽"; // <-- добавь поле в DTO если нет

            if (dto.getFileName() == null) {
                continue;
            }

            try {
                File inputFile = new File(dto.getFileName());
                BufferedImage image = ImageIO.read(inputFile);

                Graphics2D g2d = image.createGraphics();

                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int imgWidth = image.getWidth();
                int imgHeight = image.getHeight();

                int fontSize = Math.max(10, Math.min(imgWidth, imgHeight) / 10);
                int padding = Math.max(4, fontSize / 4);
                int arc = Math.max(6, fontSize / 2);
                int margin = Math.max(6, fontSize / 3);

// --- Номер сверху по центру ---
                Font indexFont = getFont().deriveFont(Font.BOLD, (float) fontSize);
                g2d.setFont(indexFont);
                FontMetrics fmIndex = g2d.getFontMetrics();

                int indexRectW = fmIndex.stringWidth(indexText) + padding * 2;
                int indexRectH = fmIndex.getHeight() + padding;
                int indexRectX = (imgWidth - indexRectW) / 2;
                int indexRectY = margin;

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                g2d.setColor(Color.BLACK);
                g2d.fillRoundRect(indexRectX, indexRectY, indexRectW, indexRectH, arc, arc);

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                g2d.setColor(Color.WHITE);
                g2d.drawString(indexText,
                        indexRectX + padding,
                        indexRectY + padding / 2 + fmIndex.getAscent());

                fontSize = Math.max(20, Math.min(imgWidth, imgHeight) / 20);
                Font nameFont = getFont().deriveFont(Font.BOLD, (float) fontSize);

// --- Название снизу по центру (с переносом строк) ---
                g2d.setFont(nameFont);
                FontMetrics fmName = g2d.getFontMetrics();

                int maxTextWidth = imgWidth - (margin * 2) - (padding * 2);
                List<String> lines = new ArrayList<>();

                if (nameText != null && !nameText.trim().isEmpty()) {
                    String[] words = nameText.trim().split("\\s+");
                    StringBuilder currentLine = new StringBuilder(words[0]);

                    for (int j = 1; j < words.length; j++) {
                        String word = words[j];
                        if (fmName.stringWidth(currentLine + " " + word) <= maxTextWidth) {
                            currentLine.append(" ").append(word);
                        } else {
                            lines.add(currentLine.toString());
                            currentLine = new StringBuilder(word);
                        }
                    }
                    lines.add(currentLine.toString());
                }

                int maxLineWidth = 0;
                for (String line : lines) {
                    maxLineWidth = Math.max(maxLineWidth, fmName.stringWidth(line));
                }

                int lineHeight = fmName.getHeight();
                int nameRectW = maxLineWidth + padding * 2;
                int nameRectH = (lineHeight * lines.size()) + padding;

// --- Цена: блок под названием ---
                boolean hasPrice = priceText != null && !priceText.trim().isEmpty();

// Считаем размеры блока цены заранее, чтобы знать суммарную высоту
                int priceRectW = 0, priceRectH = 0;
                FontMetrics fmPrice = null;
                if (hasPrice) {
                    Font priceFont = getFont().deriveFont(Font.BOLD, (float) fontSize);
                    g2d.setFont(priceFont);
                    fmPrice = g2d.getFontMetrics();
                    priceRectW = fmPrice.stringWidth(priceText) + padding * 2;
                    priceRectH = fmPrice.getHeight() + padding;
                }

                int gap = margin / 2; // зазор между блоком названия и блоком цены

// Суммарная высота обоих блоков + зазор
                int totalBlocksH = nameRectH + (hasPrice ? gap + priceRectH : 0);

// Верхняя граница блока названия
                int nameRectX = (imgWidth - nameRectW) / 2;
                int nameRectY = imgHeight - totalBlocksH - margin;

// Рисуем подложку названия
                g2d.setFont(nameFont);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                g2d.setColor(Color.BLACK);
                g2d.fillRoundRect(nameRectX, nameRectY, nameRectW, nameRectH, arc, arc);

// Рисуем строки названия
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                g2d.setColor(Color.WHITE);

                int currentY = nameRectY + padding / 2 + fmName.getAscent();
                for (String line : lines) {
                    int lineWidth = fmName.stringWidth(line);
                    int lineX = nameRectX + padding + (maxLineWidth - lineWidth) / 2;
                    g2d.drawString(line, lineX, currentY);
                    currentY += lineHeight;
                }

// Рисуем блок цены
                if (hasPrice) {
                    int priceRectX = (imgWidth - priceRectW) / 2;
                    int priceRectY = nameRectY + nameRectH + gap;

                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                    g2d.setColor(Color.BLACK);
                    g2d.fillRoundRect(priceRectX, priceRectY, priceRectW, priceRectH, arc, arc);

                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                    g2d.setColor(Color.WHITE);
                    g2d.drawString(priceText,
                            priceRectX + padding,
                            priceRectY + padding / 2 + fmPrice.getAscent());
                }

                g2d.dispose();

                String extension = dto.getFileName().substring(dto.getFileName().lastIndexOf('.') + 1);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(image, extension, baos);

                image = null;

                result.add(new ByteArrayInputStream(baos.toByteArray()));

            } catch (IOException e) {
                result.add(null);
            }
        }

        return result;
    }

    private Font getFont() {
        Font customBaseFont;
        try {
            File fontFile = new File("fonts/Rubik-SemiBold.ttf");
            customBaseFont = Font.createFont(Font.TRUETYPE_FONT, fontFile);

            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(customBaseFont);

        } catch (Exception e) {
            customBaseFont = new Font("SansSerif", Font.PLAIN, 12);
        }
        return customBaseFont;
    }


}
