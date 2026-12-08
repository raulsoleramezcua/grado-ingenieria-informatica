#include<iostream>
using namespace std;
int main()
{
    const int TMAX=50;//Tamaño máximo reservado
    int t;//Tamaño real utilizado(t<=TMAX)
    float v[TMAX];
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
    cout<<v[i]<<"->"<<i<<endl;
    return 0;
}
