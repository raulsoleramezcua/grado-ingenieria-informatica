//
// Created by Raúl on 18/02/2023.
//

#ifndef PRACTICA1_VEHICULO_H
#define PRACTICA1_VEHICULO_H

#include<string>
#include<iostream>
using namespace std;

namespace vehiculos {
    /** @brief Información asociada a un vehiculo*/
    struct Vehiculo {
        string marca, modelo, matricula;
        int afabricacion;
        float precio;

    };

    /** @brief Lee los datos de un vehiculo usando referencias
    @author admin
    @param [in,out] Vehiculo &p
    @post develve un Vehiculo con datos inicializado
    @note Se lanzan excepciones en caso de datos erroneos
    */
    void leedatos(Vehiculo &v);

    /** @brief Lee los datos de un vehiculo usando punteros
    @author admin
    @param [in,out] Vehiculo *p
    @post develve un Vehiculo con datos inicializado
    @note Se lanzan excepciones en caso de datos erroneos
    */
    void leedatos(Vehiculo *v);

    /** @brief Muestra los datos de un vehiculo usando referencias
    @author admin
    @param [in] Vehiculo &p
    @pre el valor de entrada debe estar inicializado
    @post​ muestra un vehiculo con sus datos en una linea
    */
    void muestradatos(const Vehiculo &v);

    /** @brief Muestra los datos de un vehiculo usando punteros
    @author admin
    @param [in] Vehiculo &p
    @pre el valor de entrada debe estar inicializado
    @post muestra un vehiculo con sus datos en una linea
    */
    void muestradatos(const Vehiculo *v);
    /**
    * @brief Rellena el vector de vehiculos
    * @param [in] v vector de Vehiculos
    * @param [in] tamv numero de Vehiculos
    */
    void rellenarVector(Vehiculo v[], int tamv);

    /**
    * @brief Muestra en pantalla el contenido del vector de Vehiculos
    * @param [in] v vector de Vehiculos
    * @param [in] tamv numero de Vehiculos
    * @pre tamv > 0
    * @post muestra Vehiculos de 5 en 5
    */
    void mostrarEnPantalla(const Vehiculo v[], int tamv);

    /**
    * @brief Calcula la posicion del vehículo mas caro
    * @param [in] v vector de Vehiculos inicializado
    * @param [in] tamv nº de Vehiculos
    * @pre tamv > 0
    * @return posicion del vehiculo con precio maximo
    */
    int maxPrecio(const Vehiculo v[], int tamv);

    /**
    * @brief Busca Vehiculos por matricula
    * @param [in] modelo, modelo a buscar inicializado
    * @param [in] v vector de Vehiculos inicializado
    * @param tamv numero de Vehiculos
    * @pre tamv > 0
    * @return entero con la posicion del Vehiculo
    * @note Se lanzan excepciones en caso de datos erroneos
    */
    int buscarPorMatricula(const string &matricula, const Vehiculo v[], int tamv);

    float media(Vehiculo v[],int tamv);

    void decrementaPrecio(Vehiculo v[],int tamv,float media,float porcentaje);
}
#endif //PRACTICA1_VEHICULO_H
