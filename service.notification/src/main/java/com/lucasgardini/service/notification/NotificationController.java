package com.lucasgardini.service.notification;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/notification")
public class NotificationController {

	@PostMapping()
	public ResponseEntity<Void> sendNotification(@RequestBody NotificationRequest request) {
		System.out.println("Sending notification: " + request.message() + " to " + request.email());
		return ResponseEntity.ok().build();
	}

}
