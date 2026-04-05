package pe.edu.idat.examen_final.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "planillas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Planilla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String salariobase;

    @Column(nullable = false)
    private String vacaciones;

    @Column(nullable = false)
    private String gratificacion;

    @Column(nullable = false)
    private String cts;

    @Column(nullable = false)
    private String total;

    @OneToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
}