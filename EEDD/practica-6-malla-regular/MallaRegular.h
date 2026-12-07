//
// Created by Raúl on 09/12/2023.
//

#ifndef EEDD_PR1B_MALLAREGULAR_H
#define EEDD_PR1B_MALLAREGULAR_H
#include <vector>
#include <list>
#include <cmath>

template <typename T>
class MallaRegular {
    class Casilla{
    private:
        list<T> listaPuntos;
    public:
        Casilla():listaPuntos(){}
        void insertar(const T &d){listaPuntos.push_back(d);}
        typename std::list<T>::iterator primero(){
            return listaPuntos.begin();
        }
        typename std::list<T>::iterator ultimo(){
            return listaPuntos.end();
        }
        T *buscar(const T &d){
            typename std::list<T>::iterator ite;
            while(ite!=listaPuntos.end()){
                if(*ite==d){
                    return &(*ite);
                }
                ite++;
            }
            return nullptr;
        }
        bool borrar(const T &d){
            typename std::list<T>::iterator ite;
            ite=listaPuntos.begin();
            while(ite!=listaPuntos.end()){
                if(*ite==d){
                    listaPuntos.erase(ite);
                    return true;
                }
                ite++;
            }
            return false;
        }
        unsigned Tam(){return listaPuntos.size();}
    };
    float tamCasillaX,tamaCasillaY;
    float xMini,yMini,xMaxi,yMaxi;
    unsigned taml,numCasillas;
    std::vector<std::vector<Casilla> > mat;

    Casilla *obtenerCasilla(float x,float y);
    float distancia(float x,float y,float xCentro,float yCentro);

public:
    MallaRegular(float xMini=0.0,float yMini=0.0,float xMaxi=0.0,float yMaxi=0.0,int numDiv=0);
    bool borrar(float x, float y, T &d);
    T *buscar(float x, float y, const T &d);
    void insertar(float x,float y,const T &d);
    ~MallaRegular(){}

    std::vector<T> buscarRadio(float xCentro,float yCentro,float radio);
    unsigned numElementos();
    float promedioElementosPorCasilla();
    unsigned maxElementosPorCasilla();
};
template<typename T>
MallaRegular<T>::MallaRegular(float _xMini, float _yMini, float _xMaxi, float _yMaxi,int _numDiv):xMini(_xMini), yMini(_yMini), xMaxi(_xMaxi),
                                                                                                  yMaxi(_yMaxi), numCasillas(_numDiv),taml(0){
    tamCasillaX= (xMaxi-xMini) / _numDiv;
    tamaCasillaY= (yMaxi-yMini) / _numDiv;
    mat.insert(mat.begin(), _numDiv, vector<Casilla>(_numDiv));
                                                                                                  }
template<typename T>
typename MallaRegular<T>::Casilla *MallaRegular<T>::obtenerCasilla(float x, float y) {
    int i=(x-xMini)/tamCasillaX;
    int j=(y-yMini)/tamaCasillaY;

    return &mat[i][j];
}
template<typename T>
float MallaRegular<T>::distancia(float x, float y, float xCentro, float yCentro) {
    float R=6378.0;
    float IncrX=(xCentro-x)*(M_PI/180);
    float IncrY=(yCentro-y)*(M_PI/180);
    float pri=pow(sin(IncrX/2),2)+(cos(x*(M_PI/180))*cos(xCentro*(M_PI/180))*pow(sin(IncrY/2),2));
    float seg=2*atan2(sqrt(pri),sqrt(1-pri));
    return R*seg;
}
template<typename T>
bool MallaRegular<T>::borrar(float x, float y, T &d) {
    Casilla *p= obtenerCasilla(x,y);
    taml--;
    return p->borrar(d);
}
template<typename T>
T *MallaRegular<T>::buscar(float x, float y, const T &d) {
    Casilla *p= obtenerCasilla(x,y);
    return p->buscar(d);
}
template<typename T>
void MallaRegular<T>::insertar(float x, float y, const T &d) {
    Casilla *p= obtenerCasilla(x,y);
    p->insertar(d);
    taml++;
}
template<typename T>
unsigned int MallaRegular<T>::numElementos() {
    return taml;
}
template<typename T>
float MallaRegular<T>::promedioElementosPorCasilla() {
    return (float)numElementos()/(numCasillas * numCasillas);
}
template<typename T>
std::vector<T> MallaRegular<T>::buscarRadio(float xCentro, float yCentro, float radio) {
    vector<T> toRet;

    double longiMin,longiMax,latiMin,latiMax;
    longiMin=xCentro-(radio/111.1);
    longiMax=xCentro+(radio/111.1);
    latiMin=yCentro-(radio/111.1);
    latiMax=yCentro+(radio/111.1);

    for (double i=longiMin; i<=longiMax; i=i+tamCasillaX){
        for (double j=latiMin; j<=latiMax; j=j+tamaCasillaY){
            typename list<T>::iterator ite;
            Casilla *c = obtenerCasilla(i,j);
            for (ite = c->primero(); ite != c->ultimo(); ite++) {
                float dist;
                dist = distancia(xCentro, yCentro, (*ite)->getX(), (*ite)->getY());
                if (dist <= radio) {
                    toRet.push_back(*ite);
                }
            }
        }
    }
    return toRet;
}
template<typename T>
unsigned int MallaRegular<T>::maxElementosPorCasilla() {
    unsigned max=0;
    int elemCasilla=0;
    for(int i=0;i<numCasillas;i++){
        for(int j=0;j<numCasillas;j++){
            elemCasilla=mat[i][j].Tam();
            if(elemCasilla>max){
                max=elemCasilla;
            }
        }
    }
    return max;
}
#endif //EEDD_PR1B_MALLAREGULAR_H
