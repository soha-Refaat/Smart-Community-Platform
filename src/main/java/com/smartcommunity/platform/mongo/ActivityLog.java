package com.smartcommunity.platform.mongo;

import org.springframework.data.annotation.Id;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;


@Document(collection = "activity_logs")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ActivityLog {
    @Id
    private String id;
    private Long requestId;
    /** "Request Created", "Request Approved", "Volunteer Accepted", "Request Completed" */
    private String event;
    /** Display name (or email) of the user who triggered the event. */
    private String user;
    private LocalDateTime time;
}
