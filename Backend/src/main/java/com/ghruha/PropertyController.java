package com.ghruha;

import java.util.List;
import java.util.Map;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class PropertyController {

    private final MongoTemplate mongo;

    PropertyController(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @PostMapping("/add-property")
    Map<String, String> addProperty(
            @RequestParam("property_type") String type,
            @RequestParam("property_price") int price,
            @RequestParam("property_location") String location,
            @RequestParam("property_bedrooms") int bedrooms,
            @RequestParam("property_bathrooms") int bathrooms,
            @RequestParam("property_area") int area,
            @RequestParam("property_title") String title,
            @RequestParam("property_description") String description,
            @RequestParam("property_photos") List<MultipartFile> photos) {

        // Only file names are stored, never the file bytes
        List<String> images = photos.stream().map(MultipartFile::getOriginalFilename).toList();

        mongo.insert(new Document("type", type)
                .append("price", price)
                .append("location", location)
                .append("bedrooms", bedrooms)
                .append("bathrooms", bathrooms)
                .append("area", area)
                .append("title", title)
                .append("description", description)
                .append("images", images), "properties");

        return Map.of("message", "Property added successfully");
    }

    @GetMapping("/properties")
    List<Document> getProperties() {
        Query query = new Query();
        query.fields().exclude("_id");
        return mongo.find(query, Document.class, "properties");
    }
}
