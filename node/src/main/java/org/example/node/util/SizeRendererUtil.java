package org.example.node.util;

import org.example.http.model.SizeModel;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Component
public class SizeRendererUtil {

    private final List<String> SIZE_ORDER = List.of("XXS", "XS", "S", "M", "L", "XL", "XXL", "XXXL");

    public String render(List<SizeModel> sizes, String category){
        if (category.equals("Штаны")){
            return renderSizeForPants(sizes);
        } else {
            return renderSize(sizes);
        }
    }

    public String renderSize(List<SizeModel> sizes) {
        if (sizes != null && !sizes.isEmpty()) {
            List<String> sortedSizes = sizes.stream()
                    .map(SizeModel::getName)
                    .sorted(Comparator.comparingInt((String name) -> {
                        int idx = SIZE_ORDER.indexOf(name.toUpperCase());
                        return idx == -1 ? Integer.MAX_VALUE : idx;
                    }).thenComparingDouble(name -> {
                        int idx = SIZE_ORDER.indexOf(name.toUpperCase());
                        if (idx != -1) return 0.0; // уже отсортировано по индексу
                        try {
                            return Double.parseDouble(name);
                        } catch (NumberFormatException e) {
                            return Double.MAX_VALUE;
                        }
                    }))
                    .toList();

            return String.join(", ", sortedSizes);
        }
        return "нет размеров";
    }

    public String renderSizeForPants(List<SizeModel> sizes) {
        if (sizes != null && !sizes.isEmpty()) {
            List<String> sortedSizes = sizes.stream()
                    .map(SizeModel::getName)
                    .sorted(Comparator
                            .comparingInt((String name) -> parsePantSize(name, 0))
                            .thenComparingInt(name -> parsePantSize(name, 1))
                    )
                    .toList();

            String sizesStr = String.join(", ", sortedSizes);
            return sizesStr;
        }
        return "нет размеров";
    }

    private int parsePantSize(String name, int part) {
        if (name == null) return Integer.MAX_VALUE;
        String[] parts = name.split("/");
        if (parts.length <= part) return Integer.MAX_VALUE;
        try {
            return Integer.parseInt(parts[part].trim());
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }

    public List<String> parseSizesToList(String sizes){
        return Arrays.stream(sizes.split(", ")).toList();
    }

}
