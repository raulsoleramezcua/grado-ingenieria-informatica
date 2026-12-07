//
// Created by admin on 17/10/2023.
//

#ifndef EEDD_PR1B_RUTA_H
#define EEDD_PR1B_RUTA_H
#include "Aerolinea.h"
#include <string>
#include "Aeropuerto.h"
#include <list>
class Ruta {
private:
    Aerolinea *compania;
    Aeropuerto *origen;
    Aeropuerto *destino;
    std::list<Vuelo*> RutasVuelo;
public:
    Ruta();
    Ruta(Aerolinea *comp, Aeropuerto *ori, Aeropuerto *dest);
    Ruta(const Ruta &obj);
    virtual ~Ruta();
    Aerolinea *getAerolinea() const;
    void setAerolinea(Aerolinea *comp);
    Aeropuerto *getOrigen() const;
    void setOrigen(Aeropuerto *ori);
    Aeropuerto *getDestino() const;
    void setDestino(Aeropuerto *dest);
    bool addVuelo(Vuelo v);
    int getNumVuelos();
    std::vector<Vuelo*>getVuelos();
    Ruta &operator=(const Ruta &ru);
};


#endif //EEDD_PR1B_RUTA_H
