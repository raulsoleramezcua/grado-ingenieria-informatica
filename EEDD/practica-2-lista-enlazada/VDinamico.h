//
// Created by Raúl on 27/09/2023.
//

#ifndef EEDD_PR1B_VDINAMICO_H
#define EEDD_PR1B_VDINAMICO_H
#include <iostream>
#include <algorithm>
#include <stdexcept>
#include <cmath>
#include "Aeropuerto.h"
template <typename T>
class VDinamico {
private:
    T *vc;
    unsigned long int tf,tl;
    Aeropuerto *aero;
public:
    VDinamico();
    VDinamico(unsigned int tlogi);
    VDinamico(const VDinamico<T> &objorig);
    VDinamico(const VDinamico<T> &obj, unsigned long int princi, unsigned long int elem);
    VDinamico<T> &operator=(const VDinamico<T> &elotro);
    T &operator[](unsigned long int psc);
    void ord();
    void ordRev();
    void inserta(const T &dain, unsigned long int psi=UINT_MAX);
    T borra(unsigned long int psb=UINT_MAX);
    unsigned long int busquedaOrd(const T &dtbusc);
    unsigned int tamlog() const;
    void tpot2(unsigned long int &tm);
    void auTam();
    void disTam();
    ~VDinamico();
};
/**
 * @brief constructor por defecto
 * @post inicializa tl a o y tf a 1
 */
template <typename T>
VDinamico<T>::VDinamico(){
    tl=0;
    tf=1;
    vc=new T[tf];
}
/**
 * @brief constructor parametrizado
 * @param[in] tlogi que es el tamaño logico del vector
 * @post solo inicializa el tamaño fisico y el logico,en el caso del fisico se inicializa a una potencia de 2
 */
template <typename T>
VDinamico<T>::VDinamico(unsigned int tlogi) {
    tl=tlogi;
    tf=tlogi;
    tpot2(tf);
    vc=new T[tf];
}
/**
 * @brief constructor de copia
 * @param[in] objorig que es el objeto del que copiamos
 */
template <typename T>
VDinamico<T>::VDinamico(const VDinamico &objorig): tl(objorig.tl){
    vc=new T[tf=objorig.tf];
    for(int i=0; i < objorig.tl; i++){
        vc[i]=objorig.vc[i];
    }
}
/**
 * @brief constructor copia parcial
 * @param[in] obj es el trozo de vector a copiar
 * @param[in] princi es desde donde se empieza a copiar en el vector
 * @param[in] elem es el numero de elementos a copiar en el vector
 */
template <typename T>
VDinamico<T>::VDinamico(const VDinamico<T> &obj, unsigned long int princi, unsigned long int elem) {
    if(princi > tf)
        throw std::range_error("Error,no existe ese hueco en el vector");
    if(princi + elem > tf)
        throw std::out_of_range("Error,el numero de elementos no cabe en el vector");
    int tam=elem;
    tpot2(tam);
    vc=new T[tf=tam];
    tl=elem;
    for(int i=0;i<princi+elem;i++){
        vc[i]=obj.v[i];
    }
}
/**
 * @brief operator=
 * @param[in] elotro es el otro objeto del que se van a asignar valores al vector vc
 * @post comprueba que no son iguales y después borra el vector para crear otro del mismo tamaño que el otro
 * @return devuelve el objeto ya que es una asignacion
 */
template <typename T>
VDinamico<T> &VDinamico<T>::operator=(const VDinamico<T> &elotro) {
    if(this!=&elotro){
        delete [] vc;
        tl=elotro.tl;
        vc=new T[tf=elotro.tf];
        for(long int i=0;i<tl;i++){
            vc[i]=elotro.vc[i];
        }
    }
    return *this;
}
/**
 * @brief aumenta el tamaño
 * @post aumenta solo el tamaño fisico al doble
 */
template <typename T>
void VDinamico<T>::auTam() {
    T *auvc;
    auvc = new T[tf = tf * 2];
    for (int i = 0; i < tl; i++) {
        auvc[i] = vc[i];
    }
    delete[] vc;
    vc = auvc;
}
/**
 * @brief disminuye el tamaña
 * @post disminuye solo el tamaño fisico a la mitad
 */
template <typename T>
void VDinamico<T>::disTam() {
    tf = tf / 2;
    T *auvc = new T[tf];
    for (unsigned i = 0; i < tl; i++) {
        auvc[i] = vc[i];
    }
    delete[]vc;
    vc = auvc;
}
/**
 * @brief es la funcion ordenar
 * @post ordena el vector de menor a mayor
 */
template <typename T>
void VDinamico<T>::ord() {
    sort(vc,vc+tl);
}
/**
 * @brief ordena al revés
 * @post ordena el vector de mayor a menor
 */
template <typename T>
void VDinamico<T>::ordRev() {
    sort(vc,vc+tl); //lo ordeno de menor a mayor
    int t=tl/2;//divido el tamaño logico entre 2
    T ayu;//defino un auxiliar
    for(int i=0;i<t;i++){
        ayu=vc[i];//guardo el valor del vector
        vc[i]=vc[tl-1-i];//a la primera posicion le asigno el ultimo en ese momento
        vc[tl-i-1]=ayu;//a la ultima posicion le asigno el primero en ese momento
    }
}
/**
 * @brief devuelve el tamaño logico
 *  @post devuelve el tamaño logico
 * @return tl
 */
template <typename T>
unsigned int VDinamico<T>::tamlog() const{
    return tl;
}
/**
 * @brief inserta
 * @post inserta un valor,si psi es ==UINT_MAX inserta por la derecha,si no por la posicion indicada
 * @param[in] dain
 * @param[in] psi
 */
template <typename T>
void VDinamico<T>::inserta(const T &dain, unsigned long int psi) {
    if (psi == UINT_MAX) { //como pos==UINT_MAX entonces inserta por la derecha
        if (tl == tf) {//si el tamaño logico es igual que el fisico aumenta el tamaño fisico el doble
            auTam();
        }
        vc[tl] = dain;
        tl++;
    } else {//en caso de que pos sea distinto de UINT_MAX
        if (psi > tl) {//si la pos es mayor que el tamaño logico salta esta excepcion
            throw std::out_of_range("posicion no existente en el vector");
        }

        if (tl == tf) {
            auTam();
        }
        for (int i = tl; i > psi; i--) {
            vc[i] = vc[i - 1];
        }

        vc[psi] = dain;
        tl++;
    }
}
/**
 * @brief borra
 * @post si psb==UINT_MAX entonces borra el ultimo elemento del vector,si no entonces borra por la posicion indicada
 * @param[in]psb
 * @return toRet que es una copia del dato borrado
 */
template <typename T>
T VDinamico<T>::borra(unsigned long int psb) {
    T toRet;
    if (tl==0)//si el vector esta vacio directamente salta una excepcion
        throw std::out_of_range("Posicion incorrecta");
    if (psb == UINT_MAX){//si la posicion es UINT_MAX entonces borra por el final
        if(tl*3<tf) {//si el tamaño logico es 1/3 del tamaño fisico se reduce el tamaño a la mitad
            disTam();
        }
        toRet=vc[tl - 1];//borra el ultimo elemento del vector
    }else{//si la posicion es distinta de UINT_MAX
        if (psb >= tl) //si la posicion es mayor o igual que el tamaño logico entonces
            throw std::out_of_range("Posicion incorrecta");
        if(tl*3<tf) {
            disTam();
        }
        toRet=vc[psb];
        for(unsigned i=psb; i < tl - 1; i++){//mueve desde la posicion a borrar  todos los elementos del vector hacia la izquierda
            vc[i]=vc[i+1];
        }
    }
    tl--;//siempre se disminuye el tamaño logico
    return toRet;//se devuelve el dato borrado
}
/**
 * @brief busqueda Dicotomica
 * @param[in]dtbusc que es el dato buscado en el vector
 * @return medio,que es la posicion donde ha sido encontrado el elemento,o -1 si no es encontrado
 */
template <typename T>
unsigned long int VDinamico<T>::busquedaOrd(const T &dtbusc) {
    //primero el vector debe estar ordenado de menor a mayor
    int inc = 0;
    int fin = tl - 1;
    int medio;
    while (inc <= fin) {//mientras que el inicio sea menor o igual que la posicion del final sigue buscando
        medio = (inc + fin) / 2;//calcula un punto entre inc y fin

        if (vc[medio] == dtbusc)//si lo encuentra lo devuelve
            return medio;
        else {
            if (vc[medio] < dtbusc)//si el dato de la posicion del vector es menor que el dato buscado el incicio sera el punto medio mas 1
                inc = medio + 1;
            else//si el dato de la posicion es mayor que el dato buscado el final es el medio menos 1
                fin = medio - 1;
        }
    }
    return -1;
}
/**
 * @brief transformar en potencia de 2
 * @param[in]tm que es el tamaño desde el cual queremos la siguiente potencia de 2
 */
template <typename T>
void VDinamico<T>::tpot2(unsigned long int &tm) {
    if(log2(tm) == round(log2(tm))){
        tm++;
    }
    while(log2(tm) != round(log2(tm))){
        tm++;
    }
}
/**
 * @brief Destructor
 * @post si el vector existe,entonces lo borra,de esta manera no borramos algo que ya no está
 */
template<typename T>
VDinamico<T>::~VDinamico() {
    if(vc)
        delete [] vc;
}
/**
 * @brief operator[]
 * @param[in] psc posicion donde se encuentra en el vector
 * @return vc[psc] que es el dato en la posicion psc
 */
template <typename T>
T &VDinamico<T>::operator[](unsigned long int psc){
    if (psc >= tl)
        throw std::out_of_range("Posicion incorrecta");
    return vc[psc];
}
#endif //EEDD_PR1B_VDINAMICO_H