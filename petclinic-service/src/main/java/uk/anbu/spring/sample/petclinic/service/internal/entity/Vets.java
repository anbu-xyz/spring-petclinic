package uk.anbu.spring.sample.petclinic.service.internal.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class Vets {

    // JAXB fills the list returned by getVetList(), so it has to stay mutable
    private final List<VetEntity> vets = new ArrayList<>();

    @XmlElement
    public List<VetEntity> getVetList() {
        return vets;
    }

}
