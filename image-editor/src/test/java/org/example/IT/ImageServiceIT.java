package org.example.IT;
import org.example.imageeditor.service.ImageService;
import org.example.imageeditor.config.ImageEditorConfig;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = ImageEditorConfig.class)
class ImageServiceIT {

    private File tempDir;

    @Autowired
    private ImageService imageService;


    @BeforeAll
    void setUp() throws IOException {
        tempDir = Files.createTempDirectory("image-it-test").toFile();
    }

    // Хелпер: создаёт PNG-файл нужного цвета и размера
    private File createTestImage(String name, Color color) throws IOException {
        BufferedImage img = new BufferedImage(400, 300, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, 400, 300);
        g.dispose();
        File file = new File(tempDir, name);
        ImageIO.write(img, "png", file);
        return file;
    }

    // ─── getMainImages ────────────────────────────────────────────────


    /*@Test
    @DisplayName("getMainImages: пустой список items → пустой результат")
    void testGetMainImages_emptyList() {
        List<ImageDto> result = imageService.getMainImages(List.of());
        assertTrue(result.isEmpty());
    }

    // ─── editImages ───────────────────────────────────────────────────

    @Test
    @DisplayName("editImages: сохранить результат для визуальной проверки")
    void testEditImages_visualCheck() throws IOException {
        File img = new File("D:/jprojects/myApp", "images/img_AgACAgIAAxkBAAIc0GmcO_E5yNuTszm7wxARQXfIxSXPAALDFmsbkM_hSOMd0Fe2oaB4AQADAgADeQADOgQ.jpg");

        List<ImageDto> input = List.of(
                ImageDto.builder()
                        .fileName(img.getAbsolutePath())
                        .itemName("Хусам")
                        .itemId(1L)
                        .build()
        );

        List<ImageDto> result = imageService.editImages(input);

        // Копируем результат в удобное место
        File output = new File(result.get(0).getFileName());
        File destination = new File(System.getProperty("user.home") + "/Desktop/edited_result.png");
        Files.copy(output.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);

        System.out.println("Файл сохранён: " + destination.getAbsolutePath());
        assertTrue(destination.exists());
    }

    @Test
    @DisplayName("editImages: файлы с оверлеем создаются")
    void testEditImages_outputFilesCreated() throws IOException {
        File img1 = createTestImage("item1.png", Color.BLUE);
        File img2 = createTestImage("item2.png", Color.GREEN);

        List<ImageDto> input = List.of(
                ImageDto.builder().fileName(img1.getAbsolutePath()).itemName("Куртка").itemId(1L).build(),
                ImageDto.builder().fileName(img2.getAbsolutePath()).itemName("Ботинки").itemId(2L).build()
        );

        List<ImageDto> result = imageService.editImages(input);

        assertEquals(2, result.size());
        for (ImageDto dto : result) {
            File output = new File(dto.getFileName());
            assertTrue(output.exists(), "Файл не создан: " + dto.getFileName());
            assertTrue(output.length() > 0, "Файл пустой: " + dto.getFileName());
        }
    }

    @Test
    @DisplayName("editImages: выходные файлы содержат суффикс _edited")
    void testEditImages_fileNameContainsEditedSuffix() throws IOException {
        File img = createTestImage("jacket.png", Color.RED);

        List<ImageDto> input = List.of(
                ImageDto.builder().fileName(img.getAbsolutePath()).itemName("Пальто").itemId(3L).build()
        );

        List<ImageDto> result = imageService.editImages(input);

        assertTrue(result.get(0).getFileName().contains("_edited"));
    }

    @Test
    @DisplayName("editImages: изображение остаётся читаемым после наложения оверлея")
    void testEditImages_outputIsValidImage() throws IOException {
        File img = createTestImage("shirt.png", Color.ORANGE);

        List<ImageDto> input = List.of(
                ImageDto.builder().fileName(img.getAbsolutePath()).itemName("Футболка").itemId(4L).build()
        );

        List<ImageDto> result = imageService.editImages(input);

        BufferedImage edited = ImageIO.read(new File(result.get(0).getFileName()));
        assertNotNull(edited);
        assertEquals(400, edited.getWidth());
        assertEquals(300, edited.getHeight());
    }

    @Test
    @DisplayName("editImages: itemName и itemId сохраняются в результате")
    void testEditImages_preservesMetadata() throws IOException {
        File img = createTestImage("boots.png", Color.GRAY);

        List<ImageDto> input = List.of(
                ImageDto.builder().fileName(img.getAbsolutePath()).itemName("Сапоги").itemId(99L).build()
        );

        List<ImageDto> result = imageService.editImages(input);

        assertEquals("Сапоги", result.get(0).getItemName());
        assertEquals(99L, result.get(0).getItemId());
    }*/

    @AfterAll
    void tearDown() {
        // Очищаем временные файлы
        for (File f : tempDir.listFiles()) f.delete();
        tempDir.delete();
    }
}

