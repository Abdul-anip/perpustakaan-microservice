package com.anip.anggota_service.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.anip.anggota_service.repository.AnggotaRepository;
import com.anip.anggota_service.model.Anggota;;

@Service
public class AnggotaService {
  @Autowired
  private AnggotaRepository anggotaRepository;

  public List<Anggota> getAllAnggota(){
    return anggotaRepository.findAll();
  }

  public Anggota getAnggotaById(Long id){
    return anggotaRepository.findById(id).orElse(null);
  }

  public Anggota createAnggota(Anggota anggota){
    return anggotaRepository.save(anggota);
  }

  public Anggota updateAnggota(Long id, Anggota anggota){
    Optional<Anggota> existingAnggotaOpt = anggotaRepository.findById(id);
    
    if (!existingAnggotaOpt.isPresent()) {
      return null;
    }

    Anggota existingAnggota = existingAnggotaOpt.get();

    // Update fields
    if (anggota.getNim() != null) {
      existingAnggota.setNim(anggota.getNim());
    }
    if (anggota.getNama() != null) {
      existingAnggota.setNama(anggota.getNama());
    }
    if (anggota.getAlamat() != null) {
      existingAnggota.setAlamat(anggota.getAlamat());
    }
    if (anggota.getEmail() != null) {
      existingAnggota.setEmail(anggota.getEmail());
    }
    if (anggota.getJenis_kelamin() != null) {
      existingAnggota.setJenis_kelamin(anggota.getJenis_kelamin());
    }

    return anggotaRepository.save(existingAnggota);
  }

  public void deleteAnggota(Long id){
    anggotaRepository.deleteById(id);
  }
}