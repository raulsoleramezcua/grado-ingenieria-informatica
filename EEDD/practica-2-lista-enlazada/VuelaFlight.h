//
// Created by admin on 17/10/2023.
//

#ifndef EEDD_PR1B_VUELAFLIGHT_H
#define EEDD_PR1B_VUELAFLIGHT_H
#include "Aeropuerto.h"
#include "Ruta.h"
#include "ListaEnlazada.h"
#include "VDinamico.h"

class VuelaFlight {
private:
    ListaEnlazada<Ruta> rutas;
    VDinamico<Aeropuerto> aeropuertos;
public:
    VuelaFlight();
    Ruta &buscarRutaOriDes(std::string idAeOrig,std::string idAeDest);
    ListaEnlazada<Ruta*> buscarRutaOrigen(std::string idAeOrig);
    VDinamico<Aeropuerto*> buscarAeropuertoPais(std::string pais);
    void addNuevaRuta(std::string idAeOrig,std::string idAeDest,std::string aero);
    void addNuevoAeropuerto(const std::string &i, const std::string &ide, const std::string &ti, const std::string &nom,
                            const UTM &pos,const std::string &cont, const std::string &ipais);
    ~VuelaFlight();
    void ordenaAeropuertos();
};


#endif //EEDD_PR1B_VUELAFLIGHT_H
