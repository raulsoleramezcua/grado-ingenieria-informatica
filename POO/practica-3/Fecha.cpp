//
// Created by Raúl on 04/03/2023.
//

#include "Fecha.h"
#include<iostream>
#include<ctime>
Fecha::Fecha():dia(0),mes(0),anio(0){

    time_t horaactual;
    horaactual=time(0);
    struct tm *datoshora;
    datoshora=localtime(&horaactual);

    dia=datoshora->tm_mday;
    mes=datoshora->tm_mon+1;
    anio=datoshora->tm_year+1900;
    std::cout << "Creando fecha Actual Sistema" << std::endl;
}
Fecha::Fecha(const Fecha &orig) {
    dia=orig.dia;
    mes=orig.mes;
    anio=orig.anio;
}
Fecha::Fecha(int ddia, int mmes, int aanio):
        dia(ddia),
        mes(mmes),
        anio(aanio)
{}
void Fecha::setDia(int ddia){
    if (ddia<1 || ddia>31)  {
        throw std::string("Fecha.cpp: setDia: Error dia incorrecto");
    }
    dia=ddia;
};
int Fecha::getDia() const {
    return dia;
}
void Fecha::setMes(int mmes){
    if (mmes<1 || mmes>12)  {
        throw std::string( "Fecha.cpp: setMes: Error mes incorrecto" );
    }
    mes=mmes;
};
int Fecha::getMes() const {
    return mes;
}
void Fecha::setAnio(int aanio){
    if (aanio<0)  {
        throw std::string( "Fecha.cpp: setAnio: Error anio incorrecto" );
    }
    anio=aanio;
};
int Fecha::getAnio() const {
    return anio;
}
Fecha::~Fecha() {

}
bool Fecha::operator<(const Fecha &orig){
    if(anio<orig.anio){
        return true;
    }
    else{
        if(anio==orig.anio&&mes<orig.mes){
            return true;
        }
        else{
            if(anio==orig.anio&&mes==orig.mes&&dia<orig.dia){
                return true;
            }
            else{
                return false;
            }
        }
    }
}
bool Fecha::operator==(const Fecha &orig) {
    if(anio==orig.anio&&mes==orig.mes&&dia==orig.dia){
        return true;
    }
    else{
        return false;
    }
}
bool Fecha::operator<=(const Fecha &orig){
    if(*this<orig||*this==orig){
        return true;
    }
    else{
        return false;
    }
}
bool Fecha::operator>=(const Fecha &orig){
    if(!(*this<orig)){
        return true;
    }
    else{
        return false;
    }
}
bool Fecha::operator>(const Fecha &orig){
    if(!(*this<=orig)){
        return true;
    }
    else{
        return false;
    }
}
bool Fecha::operator!=(const Fecha &orig){
    if(!(*this==orig)){
        return true;
    }
    else{
        return false;
    }
}