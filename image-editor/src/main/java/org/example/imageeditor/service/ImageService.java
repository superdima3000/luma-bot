package org.example.imageeditor.service;

import org.example.http.model.ItemModel;
import org.example.imageeditor.dto.ImageDto;

import java.io.InputStream;
import java.util.List;

public interface ImageService {

    List<ImageDto> getMainImages(List<ItemModel> items);

    List<InputStream> editImages(List<ImageDto> images, Integer current);
}
