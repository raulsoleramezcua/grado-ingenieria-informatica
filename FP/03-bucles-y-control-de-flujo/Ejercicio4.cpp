#include<iostream>
using namespace std;
int main()
{
    float t,tmax,tmin,suma=0;
    float media;
    tmax=INT_MIN;
    tmin=INT_MAX;
    for(int i=1;i<=6;i++){
        cout<<"Introduce temperatura: ";
        cin>>t;
        suma= suma+t;
        if(t>tmax){
            tmax=t;
        }
        if(t<tmin){
            tmin=t;
        }
    }
    cout<<"La temperatura media es: "<<suma/6<<" grados"<<endl;
    cout<<"La temperatura maxima es: "<<tmax<<" grados"<<endl;
    cout<<"La temperatura minima es: "<<tmin<<" grados"<<endl;
    return 0;
}
