package com.FurnGallery.util;

public class AppConstant {
    
    public static final long UNLOCK_DURATION_TIME = 30000; // 30 seconds
    public static final int ATTEMPT_TIME = 3; // 3 attempts (changed from long to int)
    
    // Roles
    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    
    // Upload Directories
    public static final String IMAGE_UPLOAD_DIR = "uploads/images/";
    public static final String MODEL_UPLOAD_DIR = "uploads/models/";
    
    // File Types
    public static final String[] ALLOWED_IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif"};
    public static final String[] ALLOWED_MODEL_EXTENSIONS = {".glb", ".gltf"};
}