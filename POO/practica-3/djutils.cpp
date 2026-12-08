//
// Created by Raúl on 04/03/2023.
//
#include "djutils.h"
void muestraTemazoPantalla(const Temazo &t){

    std::cout << "Titulo: " << t.getTitulo()  << " Interprete: " << t.getInterprete() <<
              " Duracion: " << t.getDuracion() << " Puntuacion: " << t.getPuntuacion() <<
              " Nombre Ultimo Garito:" << t.getNombreUltimoGarito() <<
              " Fecha Ultimo Uso: " << t.getfechaUltimoUso().getDia()<<"/" << t.getfechaUltimoUso().getMes() << "/" << t.getfechaUltimoUso().getAnio()
              << std::endl;
}

void muestraGaritoPantalla(const Garito &t){

    std::cout << t.getNombre() << " Direccion: " << t.getDireccion();
}

void muestraFechaPantalla(const Fecha &t){

    std::cout << "Fecha: " << t.getDia() << "/" << t.getMes() << "/" << t.getAnio() <<std::endl;
}

void leeGaritoTeclado(Garito &t){
    std::string cad;
    int a;

    std::cout << "Introduce el Nombre: ";
    std::getline(std::cin >> std::ws, cad);
    t.setNombre(cad);

    std::cout << "Introduce el Direccion: ";
    std::getline(std::cin >> std::ws, cad);
    t.setDireccion(cad);

}