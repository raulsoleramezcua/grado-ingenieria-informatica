//
// Created by Raúl on 28/09/2023.
//

#ifndef EEDD_PR1B_UTM_H
#define EEDD_PR1B_UTM_H


class UTM {
private:
    float lat;
    float longi;
public:
    UTM();
    UTM(const UTM &objorig);
    UTM(const float &la,const float &lo);
    float getLat() const;
    float getLongi() const;
    UTM& setLat(float la);
    UTM& setLongi(float lo);
};


#endif //EEDD_PR1B_UTM_H
