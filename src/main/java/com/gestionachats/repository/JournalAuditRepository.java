package com.gestionachats.repository;

import com.gestionachats.model.JournalAudit;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalAuditRepository extends JpaRepository<JournalAudit, Long> {

    List<JournalAudit> findTop200ByOrderByDateDesc();

    List<JournalAudit> findTop200ByDocumentContainingIgnoreCaseOrderByDateDesc(String document);

    List<JournalAudit> findByDocumentOrderByDateAsc(String document);
}
