package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.Sentiment;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SentimentRepository
    extends JpaRepository<Sentiment, Long>,
            JpaSpecificationExecutor<Sentiment> {
}