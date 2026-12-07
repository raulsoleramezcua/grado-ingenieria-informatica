//
// Created by Raúl on 25/11/2023.
//

#include "THashAerop.h"
/**
 * @brief constructor por defecto de la clase THashAerop
 * @param[in] maxElementos
 * @param[in] landa
 */
THashAerop::THashAerop(unsigned long maxElementos, double landa):tamf(numPrimoMayor(maxElementos/landa)),tabla(tamf,Entrada()),taml(0),maxColis(0),sumaColisiones(0) {
    primoMenor= numPrimoMenor(tamf);
}
/**
 * @brief contructor copia de la clase THashAerop
 * @param[in] orig
 */
THashAerop::THashAerop(const THashAerop &orig): tamf(orig.tamf), tabla(orig.tabla), taml(orig.taml), maxColis(orig.maxColis), sumaColisiones(orig.sumaColisiones), colismas10(orig.colismas10), primoMenor(orig.primoMenor) {

}
/**
 * operator= de la clase THashAerop
 * @param[in] orig
 * @return devuelve el objeto al que se le ha guardado la asignacion
 */
THashAerop &THashAerop::operator=(const THashAerop &orig) {
    if(this!=&orig){
        tamf=orig.tamf;
        taml=orig.taml;
        tabla=orig.tabla;
        maxColis=orig.maxColis;
        colismas10=orig.colismas10;
        sumaColisiones=orig.sumaColisiones;
        primoMenor=orig.primoMenor;
    }
    return *this;
}
/**
 * @brief esPrimo
 * @param[in] num
 * @post comprueba si un numero es primo
 * @return
 */
bool THashAerop::esPrimo(unsigned int num) {
    for(int i=2;i<=num/2;i++){
        if(num%i==0){
            return false;
        }
    }
    return true;
}
/**
 * @brief numPrimoMenor
 * @param[in] num
 * @return n,que es el primer primo menor del que se pasa por cabecera
 */
int THashAerop::numPrimoMenor(unsigned int num) {
    int n=num-1;
    while(!esPrimo(n)){
        n--;
    }
    return n;
}
/**
 * @brief numPrimo mayor
 * @param[in] num
 * @return n,que es el primer primo mayor del que se pasa por cabecera
 */
int THashAerop::numPrimoMayor(unsigned int num) {
    int n=num;
    while(!esPrimo(n)){
        n++;
    }
    return n;
}
/**
 * @brief fhash1
 * @param[in] clave
 * @param[in] num
 * @post calcula la posicion en la tabla
 * @return pos,la posicion en la tabla hash
 */
unsigned THashAerop::fhash1(unsigned int clave, int num) {
    unsigned long pos;
    pos=(clave+(num*num))%tamf;
    return pos;
}
/**
 * @brief fhash2
 * @param[in] clave
 * @param[in] num
 * @post calcula la posicion en la tabla
 * @return pos,la posicion en la tabla hash
 */
unsigned THashAerop::fhash2(unsigned int clave, int num) {
    unsigned long pos1,pos2;
    pos1=clave%tamf;
    pos2=(pos1+(num*(1+(clave%(primoMenor)))))%tamf;
    return pos2;
}
/**
 * @brief fhash3
 * @param[in] clave
 * @param[in] num
 * @post calcula la posicion en la tabla
 * @return pos,la posicion en la tabla hash
 */
unsigned THashAerop::fhash3(unsigned int clave, int num) {
    unsigned long pos1,pos2;
    pos1=clave%tamf;
    pos2=(pos1+(num*(primoMenor-(clave%(primoMenor)))))%tamf;
    return pos2;
}
/**
 * @brief buscar
 * @param[in] clave
 * @param[in] iata
 * @post busca un Aeropuerto en la tabla hash
 * @return un puntero a aeropuerto
 */
Aeropuerto* THashAerop::buscar(unsigned long clave, const std::string &iata) {
    int n=0,nt=0;
    Aeropuerto *dtbuscado;
    while(nt<tabla.size()){
        //nt = fhash1(clave, n);
        nt= fhash2(clave,n);
        //nt= fhash3(clave,n);
        if(tabla[nt].Iata==iata&&tabla[nt].estado==OCUPADA){
            dtbuscado= (&tabla[nt].dato);
            return dtbuscado;
        }else{
            if(tabla[nt].estado==LIBRE){
                return nullptr;
            }else{
                n++;
            }
        }
    }
}
/**
 * @brief insertar
 * @param[in] clave
 * @param[in] iata
 * @param[in] aero
 * @post calcula la posicion e inserta el dato en la tabla hash
 * @return true si ha insertado el dato y false si no
 */
bool THashAerop::insertar(unsigned long clave,const std::string &iata, const Aeropuerto &aero) {
    int n=0,nt=0;
    while(nt<tabla.size()) {
        //nt = fhash1(clave, n);
        nt= fhash2(clave,n);
        //nt= fhash3(clave,n);
        if (tabla[nt].estado == LIBRE || tabla[nt].estado == DISPONIBLE) {
            taml++;
            tabla[nt].dato = aero;
            tabla[nt].clave = clave;
            tabla[nt].Iata = aero.getIata();
            tabla[nt].estado = OCUPADA;
            if(n>10){
                colismas10++;
            }
            if(n>maxColis){
                maxColis=n;
            }
            sumaColisiones=sumaColisiones+n;
            return true;
        } else {
            if (tabla[nt].Iata==iata) {
                return false;
            }else{
                n++;
            }
        }
    }
}
/**
 * @brief borrar
 * @param[in] clave
 * @param[in] iata
 * @post busca el dato a borrar y si lo encuentra lo borra
 * @return true si lo ha borrado,false si no
 */
bool THashAerop::borrar(unsigned long clave, const std::string &iata) {
    int n=0,nt=0;
    while(nt<tabla.size()){
        //nt = fhash1(clave, n);
        nt= fhash2(clave,n);
        //nt= fhash3(clave,n);
        if(tabla[nt].Iata==iata&&tabla[nt].estado==OCUPADA){
                tabla[nt].estado=DISPONIBLE;
                taml--;
                return true;
        }else{
            if(tabla[nt].estado==LIBRE){
                return false;
            }else{
                n++;
            }
        }
    }
}
/**
 * @brief djb2
 * @param[in] str
 * @return hash
 */
unsigned long THashAerop::djb2(std::string str) {
    unsigned long hash=5381;
    int c;
    int n=str.length();
    for(int i=0;i<n;i++){
        c=str[i];
        hash=((hash<<5)+hash)+c;
    }
    return hash;
}
/**
 * @brief tamTablaHash
 * @return tamf
 */
unsigned int THashAerop::tamTablaHash() {
    return tamf;
}
/**
 * @brief mas10
 * @return colismas10
 */
unsigned int THashAerop::mas10() {
    return colismas10;
}
/**
 * @brief numAeropuertos
 * @return taml
 */
unsigned int THashAerop::numAeropuertos() {
    return taml;
}
/**
 * @brief factorDeCarga
 * @post calcula el factor de carga de la tabla
 * @return taml/tamf
 */
float THashAerop::factorDeCarga() {
    return (float)taml/tamf;
}
/**
 * @brief maxColisiones
 * @return maxColis
 */
unsigned long THashAerop::maxColisiones() {
    return maxColis;
}
/**
 * @brief mediaColisiones
 * @post calcula el promedio de colisiones de la tabla
 * @return sumaColisiones/taml
 */
float THashAerop::mediaColisiones() {
    return (float)sumaColisiones/taml;
}
/**
 * @brief destructor de la clase THashAerop
 */
THashAerop::~THashAerop() {
    
}
/**
 * @brief getAeropuertos
 * @post obtiene todos los aeropuertos de la tabla hash
 * @return toRet que es un vector de punteros a aeropuerto
 */
std::vector<Aeropuerto*> THashAerop::getAeropuertos() {
    std::vector<Aeropuerto*> toRet;
    for(int i=0;i<tabla.size();i++){
        toRet.push_back (&tabla[i].dato);
    }
    return toRet;
}