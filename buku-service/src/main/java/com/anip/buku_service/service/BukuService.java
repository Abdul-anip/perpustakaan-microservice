package com.anip.buku_service.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.anip.buku_service.model.Buku;
import com.anip.buku_service.repository.BukuRepository;

@Service
public class BukuService {
  @Autowired
  private BukuRepository bukuRepository;

  public List<Buku> getAllBuku(){
    return bukuRepository.findAll();
  }

  public Buku getBukuById(Long id){
    return bukuRepository.findById(id).orElse(null);
  }

  public Buku createBuku(Buku buku){
    return bukuRepository.save(buku);
  }

  public Buku updateBuku(Long id, Buku buku){
    Optional<Buku> existingBukuOpt = bukuRepository.findById(id);
    
    if (!existingBukuOpt.isPresent()) {
      return null;
    }

    Buku existingBuku = existingBukuOpt.get();

    if (buku.getJudul() != null) {
      existingBuku.setJudul(buku.getJudul());
    }
    if (buku.getPengarang() != null) {
      existingBuku.setPengarang(buku.getPengarang());
    }
    if (buku.getPenerbit() != null) {
      existingBuku.setPenerbit(buku.getPenerbit());
    }
    if (buku.getTahun_terbit() != null) {
      existingBuku.setTahun_terbit(buku.getTahun_terbit());
    }

    return bukuRepository.save(existingBuku);
  }

  public void deleteBuku(Long id){
    bukuRepository.deleteById(id);
  }
}