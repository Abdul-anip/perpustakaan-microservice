package com.anip.peminjaman_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "peminjamans")
public class Peminjaman {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long bukuId;
    private Long anggotaId;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate tanggalPinjam;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate tanggalKembali;
}
