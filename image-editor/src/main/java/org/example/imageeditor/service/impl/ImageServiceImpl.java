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
                            .build();
                })
                .toList();
    }

    @Override
    public List<InputStream> editImages(List<ImageDto> images) {
        List<InputStream> result = new ArrayList<>();

        for (int i = 0; i < images.size(); i++) {


            ImageDto dto = images.get(i);
            String indexText = String.valueOf(i + 1);
            String nameText = dto.getItemName();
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

                // Размер шрифта пропорционален меньшей стороне изображения
                int fontSize = Math.max(12, Math.min(imgWidth, imgHeight) / 12);
                int padding = Math.max(4, fontSize / 4);
                int arc = Math.max(6, fontSize / 2);
                int margin = Math.max(6, fontSize / 3);

                // --- Номер сверху по центру (красный текст) ---
                Font indexFont = new Font("SansSerif", Font.BOLD, fontSize);
                g2d.setFont(indexFont);
                FontMetrics fmIndex = g2d.getFontMetrics();

                int indexRectW = fmIndex.stringWidth(indexText) + padding * 2;
                int indexRectH = fmIndex.getHeight() + padding;
                int indexRectX = (imgWidth - indexRectW) / 2;
                int indexRectY = margin;

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
                g2d.setColor(Color.BLACK);
                g2d.fillRoundRect(indexRectX, indexRectY, indexRectW, indexRectH, arc, arc);

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                g2d.setColor(Color.RED);
                g2d.drawString(indexText,
                        indexRectX + padding,
                        indexRectY + padding / 2 + fmIndex.getAscent());

                // --- Название снизу по центру (белый текст) ---
                Font nameFont = new Font("SansSerif", Font.BOLD, fontSize);
                g2d.setFont(nameFont);
                FontMetrics fmName = g2d.getFontMetrics();

                int nameRectW = fmName.stringWidth(nameText) + padding * 2;
                int nameRectH = fmName.getHeight() + padding;
                int nameRectX = (imgWidth - nameRectW) / 2;
                int nameRectY = imgHeight - nameRectH - margin;

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
                g2d.setColor(Color.BLACK);
                g2d.fillRoundRect(nameRectX, nameRectY, nameRectW, nameRectH, arc, arc);

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                g2d.setColor(Color.WHITE);
                g2d.drawString(nameText,
                        nameRectX + padding,
                        nameRectY + padding / 2 + fmName.getAscent());

                g2d.dispose();

                // Пишем в память, не в файл
                String extension = dto.getFileName().substring(dto.getFileName().lastIndexOf('.') + 1);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(image, extension, baos);

                // BufferedImage сразу становится доступна для GC
                image = null;

                result.add(new ByteArrayInputStream(baos.toByteArray()));

            } catch (IOException e) {
                result.add(null);
            }
        }

        return result;
    }


}
