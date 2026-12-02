package com.FurnGallery.controller;

import com.FurnGallery.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;

@Controller
public class ModelViewController {

    @Autowired
    private ProductService productService;

    @GetMapping("/models/{fileName:.+}")
    @ResponseBody
    public ResponseEntity<byte[]> getModelFile(@PathVariable String fileName) {
        try {
            byte[] modelData = productService.getModelFile(fileName);
            
            HttpHeaders headers = new HttpHeaders();
            String fileExtension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
            
            MediaType mediaType;
            switch (fileExtension) {
                case "glb":
                    mediaType = MediaType.parseMediaType("model/gltf-binary");
                    break;
                case "gltf":
                    mediaType = MediaType.parseMediaType("model/gltf+json");
                    break;
                case "bin":
                    mediaType = MediaType.APPLICATION_OCTET_STREAM;
                    break;
                default:
                    mediaType = MediaType.APPLICATION_OCTET_STREAM;
            }
            
            headers.setContentType(mediaType);
            headers.setContentDispositionFormData("filename", fileName);
            headers.setCacheControl("max-age=31536000"); // Cache for 1 year
            
            return new ResponseEntity<>(modelData, headers, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}