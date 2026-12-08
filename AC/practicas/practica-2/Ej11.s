.data
v: .word 6,1,6,7,2,3,6,-3,6,1,-2,3,-5,2,6
.text
la t0,v
li a7,1
lw a1,0,t0
li a2,15
bucle:
    lw a3,0,t0
    addi t0,t0,4
    addi a2,a2,-1
    bne a1,a3,control
    addi a0,a0,1
    control:
        blt zero,a2,bucle
        
    ecall
