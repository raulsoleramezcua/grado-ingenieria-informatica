//
// Created by admin on 17/10/2023.
//

#ifndef EEDD_PR1B_RUTA_H
#define EEDD_PR1B_RUTA_H
#include <string>
#include "Aeropuerto.h"

class Ruta {
private:
    std::string aerolinea;
    Aeropuerto *origen;
    Aeropuerto *destino;
public:
    Ruta();
    Ruta(const std::string &aero, Aeropuerto *ori, Aeropuerto *dest);
    Ruta(const Ruta &obj);
    virtual ~Ruta();
    const std::string &getAerolinea() const;
    void setAerolinea(const std::string &_aero);
    Aeropuerto *getOrigen() const;
    void setOrigen(Aeropuerto *ori);
    Aeropuerto *getDestino() const;
    void setDestino(Aeropuerto *dest);
    Ruta &operator=(const Ruta &ru);
};


#endif //EEDD_PR1B_RUTA_H
