#include<iostream>
using namespace std;
int main()
{
    const int TMAX=50;
    int t,suma;
    float v[TMAX];
    suma=0;
    do{
    cout<<"Introduce tamaño del vector(Entre 0 y "<<TMAX<<endl;
    cin>>t;
    }while(t<=0||t>TMAX);
    for(int i=0;i<t;i++)
    {
        cout<<"Introduce un elemento: ";
        cin>>v[i];
    }
    for(int i=0;i<t;i++)
    {
       suma=suma+v[i] ;
       cout<< suma <<endl;
    }
    return 0;
}
