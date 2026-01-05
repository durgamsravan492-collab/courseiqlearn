package com.courseiqlearn.dlq;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DlqRepository extends JpaRepository<DlqEntry, String> {}

