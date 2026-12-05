package com.example.hms.dto;

import com.example.hms.entity.Role;

/**
 * Project Name : Hospital Management System
 * Module       : Authentication - Registration Response
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Returns the registration result after creating a user account.
 * The user's password is never exposed in this response.
 */

public record RegisterResponse(

        // Registration success message
        String message,

        // Newly generated user ID
        Long userId,

        // Registered user's name
        String name,

        // Registered user's email
        String email,

        // Assigned user role
        Role role

) {
}