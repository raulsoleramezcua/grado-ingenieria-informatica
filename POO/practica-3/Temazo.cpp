//
// Created by Raúl on 04/03/2023.
//
#include "Temazo.h"
Temazo::Temazo():titulo("NoTitulo"),interprete("NoInterprete"),duracion(0),nombreUltimoGarito("NoNombre"),fechaUltimoUso(Fecha()),puntuacion(0){}
Temazo::Temazo(const Temazo &orig) {
    titulo=orig.titulo;
    interprete=orig.interprete;
    puntuacion=orig.puntuacion;
    duracion=orig.duracion;
    nombreUltimoGarito=orig.nombreUltimoGarito;
    fechaUltimoUso=orig.fechaUltimoUso;
}
Temazo::Temazo(const std::string &ttitulo,const std::string &iinterprete,const int &dduracion,const std::string &nnombreUltimoGarito,const Fecha &ffechaUltimoUso,int ppuntuacion):
        titulo(ttitulo),
        interprete(iinterprete),
        duracion(dduracion),
        nombreUltimoGarito(nnombreUltimoGarito),
        fechaUltimoUso(ffechaUltimoUso),
        puntuacion(ppuntuacion)
{}
void Temazo::setTitulo(const std::string &ttitulo){
    titulo=ttitulo;
}
std::string Temazo::getTitulo()const{
    return titulo;
}
void Temazo::setInterprete(const std::string &iinterprete) {
    interprete=iinterprete;
}
std::string Temazo::getInterprete() const {
    return interprete;
}
void Temazo::setDuracion(const int &dduracion) {
    duracion=dduracion;
}
int Temazo::getDuracion() const {
    return duracion;
}
int Temazo::getPuntuacion() const {
    return puntuacion;
}
void Temazo::setnombreUltimoGarito(const std::string &nnombreUltimoGarito) {
    nombreUltimoGarito=nnombreUltimoGarito;
}
std::string Temazo::getNombreUltimoGarito() const {
    return nombreUltimoGarito;
}
void Temazo::setfechaUltimoUso(const Fecha &ffechaUltimoUso) {
    fechaUltimoUso=ffechaUltimoUso;
}
Fecha Temazo::getfechaUltimoUso() const {
    return fechaUltimoUso;
}
Temazo::~Temazo() {

}

