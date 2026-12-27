
package com.hcl.booksapi.repository;

import com.hcl.booksapi.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    // Derived query: search using the author's name
    List<Book> findByAuthor_NameContainingIgnoreCase(String name);

    // Custom JPQL query: search title, author name, or category
    @Query("""
            SELECT b FROM Book b
            WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(b.author.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(b.category) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Book> searchBooks(@Param("keyword") String keyword);

    // Find books belonging to a particular author
    List<Book> findByAuthor_Id(Long authorId);
}
