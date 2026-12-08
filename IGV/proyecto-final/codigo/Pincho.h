//
// Created by Raúl on 06/12/2024.
//

#ifndef PR3B_PINCHO_H
#define PR3B_PINCHO_H


class Pincho {
private:
    float x;
    float y;
    float z;
public:
    Pincho(float _x,float _y,float _z){
        x=_x;
        y=_y;
        z=_z;
    }
    float getX(){
        return x;
    }
    float getY(){
        return y;
    }
    float getZ(){
        return z;
    }
};


#endif //PR3B_PINCHO_H
