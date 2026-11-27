package br.com.senac.rentacar.domain.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String nome;

    public String cpf;

    public String telefone;

    public String email;

    // multilocacao: empresa dona do cadastro (null = cliente que se cadastrou sozinho pelo site)
    public Long empresaId;

    // lado "um" da relacao: um cliente tem varias locacoes (o dono da FK e Locacao.cliente)
    @OneToMany(mappedBy = "cliente")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    public List<Locacao> locacoes = new ArrayList<>();
}
