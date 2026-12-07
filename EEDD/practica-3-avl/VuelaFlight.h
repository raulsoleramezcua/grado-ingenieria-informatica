//
// Created by admin on 17/10/2023.
//

#ifndef EEDD_PR1B_VUELAFLIGHT_H
#define EEDD_PR1B_VUELAFLIGHT_H
#include "Aeropuerto.h"
#include "Ruta.h"
#include "ListaEnlazada.h"
#include "VDinamico.h"
#include "Aerolinea.h"
#include "AVL.h"
class VuelaFlight {
private:
    ListaEnlazada<Ruta> rutas;
    VDinamico<Aeropuerto> aeropuertos;
    AVL<Aerolinea> work;
public:
    VuelaFlight();
    Ruta &buscarRutaOriDes(std::string idAeOrig,std::string idAeDest);
    ListaEnlazada<Ruta*> buscarRutaOrigen(std::string idAeOrig);
    VDinamico<Aeropuerto*> buscarAeropuertoPais(std::string pais);
    void addNuevaRuta(std::string idAeOrig,std::string idAeDest,std::string IdAeroli);
    void addNuevoAeropuerto(const std::string &i, const std::string &ide, const std::string &ti, const std::string &nom,
                            const UTM &pos,const std::string &cont, const std::string &ipais);
    ~VuelaFlight();
    void ordenaAeropuertos();
    Aerolinea *buscaAerolinea(const std::string &icaoAeroli);
    VDinamico<Aerolinea*> buscaAerolineasActivas();
    void addNuevaAerolinea(unsigned int id,const std::string &icao,const std::string &nombre,const std::string &pais,const bool &activo);
};


#endif //EEDD_PR1B_VUELAFLIGHT_H
