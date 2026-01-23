package org.example.plugin.Megawalls;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;


@Entity
@Table(name="PlayerData")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlayerData {

    @Id
    public UUID id;

    @Column(name = "SelectedClass", nullable = true)
    public String selectedClass;
}
