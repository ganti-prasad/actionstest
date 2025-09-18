package com.example.demo.persistence.repo;

import com.example.demo.persistence.model.Book;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

/**
 * * Making good use of Spring Data, I define my own Book repository 
 */
public interface BookRepository  extends CrudRepository<Book, Long>{
    List<Book> findByTitle(String title);
    List<Book> findByAuthor(String author);
}
