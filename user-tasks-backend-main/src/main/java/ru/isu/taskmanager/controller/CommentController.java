package ru.isu.taskmanager.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.isu.taskmanager.model.Comment;
import ru.isu.taskmanager.repository.CommentRepository;

import java.sql.Timestamp;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CommentController {
    @Autowired
    private CommentRepository commentRepository;

    @GetMapping("/comments")
    public ResponseEntity<List<Comment>> getAllComment(){
        List<Comment> comments = commentRepository.findAll();
        return ResponseEntity.ok(comments);
    }

    @GetMapping("/comment/{commentId}")
    public ResponseEntity<Comment> getCommentById(@PathVariable Integer commentId){
        Comment comment = commentRepository.findById(commentId).orElse(null);
        if(comment == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(comment);
    }

    @PostMapping("/addComment")
    public ResponseEntity<Comment> createComment(@RequestBody Comment comment){
        Comment comment1 = commentRepository.save(comment);
        comment.setTimestamp(new Timestamp(System.currentTimeMillis()));
        return ResponseEntity.status(HttpStatus.CREATED).body(comment1);
    }

    @PostMapping("/updateComment/{commentId}")
    public ResponseEntity<Comment> updateComment(@RequestBody Comment comment, @PathVariable Integer commentId){
        Comment comment1 = commentRepository.findById(commentId).orElse(null);
        if(comment1 == null){
            return ResponseEntity.notFound().build();
        }
        comment1.setContent(comment.getContent());
        comment1.setTimestamp(new Timestamp(System.currentTimeMillis()));
        comment1.setTaskId(comment.getTaskId());
        comment1.setUserId(comment.getUserId());
        commentRepository.save(comment1);
        return ResponseEntity.ok(comment1);
    }

    @PostMapping("/deleteComment/{commentId}")
    public ResponseEntity<?> deleteComment(@PathVariable Integer commentId){
        Comment comment = commentRepository.findById(commentId).orElse(null);
        if(comment == null){
            return ResponseEntity.notFound().build();
        }
        commentRepository.delete(comment);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/comments/task/{taskId}")
    public ResponseEntity<List<Comment>> getCommentsByTaskId(@PathVariable Integer taskId){
        List<Comment> comments = commentRepository.findByTaskId(taskId);
        return ResponseEntity.ok(comments);
    }

}
