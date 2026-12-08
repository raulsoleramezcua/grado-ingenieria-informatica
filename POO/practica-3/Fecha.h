//
// Created by Raúl on 04/03/2023.
//

#ifndef PRACTICA_3_FECHA_H
#define PRACTICA_3_FECHA_H


class Fecha {
private:
    int dia=0,mes=0,anio=0;
public:
    Fecha();
    Fecha(const Fecha &orig);
    Fecha(int ddia,int mmes,int aanio);
    void setDia(int ddia);
    int getDia() const;
    void setMes(int mmes);
    int getMes() const;
    void setAnio(int aanio);
    int getAnio() const;
    virtual ~Fecha();
    bool operator<(const Fecha &orig);
    bool operator==(const Fecha &orig);
    bool operator<=(const Fecha &orig);
    bool operator>(const Fecha &orig);
    bool operator>=(const Fecha &orig);
    bool operator !=(const Fecha &orig);
};



#endif //PRACTICA_3_FECHA_H
