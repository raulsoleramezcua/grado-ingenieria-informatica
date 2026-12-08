/**
 * @file main.cpp
 * @author Casipro Gramo
 * @author Yoyapro GRamo
 *
 * @date Fecha estelar 20160309
 */
#include<iostream>
#include <cstdlib>
#include <string>
#include <sstream>
#include <fstream>

#include "Informe.h"
#include "Piloto.h"

using namespace std;

/**
 * @todo Ver el enunciado del ejercicio 5 de la práctica
 */
int main ( int argc, char** argv )
{
    string datosPilotos[5] = {"Dameron Poe;Jakku;100;123456;---",
                              "Anakin Skywalker;Tatooine;133;126756;Derribados 3 cazas enemigos",
                              "Han Solo;Corellia;247;126786;Impacto en motor izquierdo",
                              "Chewbacca;Kashyyk;115;136786;---",
                              "Leia Organa;Alderaan;3;126336;Derribados 10 cazas enemigos"};
    string datosNaves[5] = {"Kuat Systems;Delta-7;1",
                            "Kuat Systems;Delta-7B;1",
                            "Incom Corporation;T-65B X-wing;1",
                            "Koensayr Manufacturing;Y-wing;2",
                            "Kuat Systems;A-wing;1"};
    string datosDroides[5] = {"Industrial Automation;R2-D2",
                              "Industrial Automation;R2-KT",
                              "AccuTronics;R3-D3",
                              "AccuTronics;R3-KT",
                              "Arakyd Industries;C3PO"};

    Piloto vPilotos[5];
    StarFighter vNaves[5];
    Droide vDroides[5];
    vPilotos[0].setNombre("Dameron Poe").setNacionalidad("Jakku").setNumMisiones(100).
            setFechaUltimaMision(123456).setIncidenciasUltimaMision("---");
    vPilotos[1].setNombre("Anakin Skywalker").setNacionalidad("Tatooine").setNumMisiones(133).
            setFechaUltimaMision(126756).setIncidenciasUltimaMision("Derribados 3 cazas enemigos");
    vPilotos[2].setNombre("Han Solo").setNacionalidad("Corellia").setNumMisiones(247).
            setFechaUltimaMision(126786).setIncidenciasUltimaMision("Impacto en motor izquierdo");
    vPilotos[3].setNombre("Chewbacca").setNacionalidad("Kashyyk").setNumMisiones(115).
            setFechaUltimaMision(136786).setIncidenciasUltimaMision("---");
    vPilotos[4].setNombre("Leia Organ").setNacionalidad("Alderaan").setNumMisiones(3).
            setFechaUltimaMision(126336).setIncidenciasUltimaMision("---");

    vNaves[0].setMarca("Kuat Systems").setModelo("Delta-7").setNumPlazas(1);
    vNaves[1].setMarca("Kuat Systems").setModelo("Delta-7B").setNumPlazas(1);
    vNaves[2].setMarca("Incom Corporation").setModelo("T-65B X-wing").setNumPlazas(1);
    vNaves[3].setMarca("Koensayr Manufacturing").setModelo("Y-wing").setNumPlazas(2);
    vNaves[4].setMarca("Kuat Systems").setModelo("A-wing").setNumPlazas(1);

    vDroides[0].setMarca("Industrial Automation").setModelo("R2-D2");
    vDroides[1].setMarca("Industrial Automation").setModelo("R2-KT");
    vDroides[2].setMarca("AccuTronics").setModelo("R3-D3");
    vDroides[3].setMarca("AccuTronics").setModelo("R3-KT");
    vDroides[4].setMarca("Arakyd Industries").setModelo("C3PO");
    /*
    vPilotos[0].setNave(&vNaves[1]).setDroide(&vDroides[2]);
    vPilotos[1].setNave(&vNaves[3]).setDroide(&vDroides[0]);
    vPilotos[2].setNave(&vNaves[0]).setDroide(&vDroides[1]);
    /*
    Informe informe1=vPilotos[0].generaInforme();
    Informe informe2=vPilotos[1].generaInforme();
    std::cout << "Informe1: " << informe1.toCSV()<< std::endl;
    std::cout << "Informe2: " << informe2.toCSV()<< std::endl;
     */
    vDroides[2].setAveriado(true);
    try {
        vPilotos[0].setNave(&vNaves[1]).setDroide(&vDroides[2]);
    }catch(std::invalid_argument &e){
        std::cerr<<e.what();
    }
    return 0;
}
