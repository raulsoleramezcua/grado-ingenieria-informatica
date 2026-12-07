//
// Created by Raúl on 25/11/2023.
//

#ifndef EEDD_PR1B_THASHAEROP_H
#define EEDD_PR1B_THASHAEROP_H
#include "Aeropuerto.h"
#include <vector>

enum condicion{LIBRE,OCUPADA,DISPONIBLE};
class THashAerop {
private:
    class Entrada{
    public:
        unsigned long clave;
        std::string Iata;
        condicion estado;
        Aeropuerto dato;
        Entrada(): Iata(""),estado(LIBRE),clave(0),dato(Aeropuerto()){}
        Entrada(const unsigned long &_clave,const std::string &_iata,const condicion &_estado,const Aeropuerto &_dato):clave(_clave),Iata(_iata),estado(_estado),dato(_dato){}
        ~Entrada(){}
    };

    unsigned long tamf;
    unsigned long taml;
    unsigned long maxColis;
    unsigned long colismas10;
    unsigned long sumaColisiones;
    unsigned long primoMenor;
    std::vector<Entrada> tabla;

    bool esPrimo(unsigned num);
    int numPrimoMenor(unsigned num);
    int numPrimoMayor(unsigned num);
    unsigned fhash1(unsigned clave,int num);
    unsigned fhash2(unsigned clave,int num);
    unsigned fhash3(unsigned clave,int num);
public:
    THashAerop(unsigned long maxElementos,double landa);
    THashAerop(const THashAerop &orig);
    THashAerop& operator=(const THashAerop &orig);
    unsigned int tamTablaHash();
    unsigned int mas10();
    unsigned int numAeropuertos();
    float factorDeCarga();
    unsigned long maxColisiones();
    float mediaColisiones();
    ~THashAerop();
    std::vector<Aeropuerto*> getAeropuertos();
    Aeropuerto *buscar(unsigned long clave,const std::string &iata);
    bool insertar(unsigned long clave,const std::string &iata,const Aeropuerto &aero);
    bool borrar(unsigned long clave,const std::string &iata);
    unsigned long djb2(std::string str);
};


#endif //EEDD_PR1B_THASHAEROP_H
