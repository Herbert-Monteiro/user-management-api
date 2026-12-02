package com.herbertmonteiro.usermanagementapi.entity;
import  jakarta.persistence.*;
import lombok.*;
import jakarta.persistence.Version;
import java.time.LocalDateTime;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String author;

    @Column(unique = true)
    private String isbn;

    private Integer quantity;
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Version
    private Long version;

}
