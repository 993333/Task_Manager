package ru.isu.taskmanager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name="comment")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "task_id", nullable = false)
    private Integer taskId;
    @NotBlank
    @Column(name = "content")
    private String content;
    @Column(name = "timestamp")
    private Timestamp timestamp;

    public Comment(Integer userId, Integer taskId, String content, Timestamp timestamp) {
        this.userId = userId;
        this.taskId = taskId;
        this.content = content;
        this.timestamp = timestamp;
    }

}
