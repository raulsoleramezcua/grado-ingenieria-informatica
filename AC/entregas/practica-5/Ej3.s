.data
v: .word 52	96	7	24	15	25	56	5	20	78	72	24	38	29	94	33	6	35	38	42	66	21	39	30	67
    .word 84	82	64	73	62	4	2	52	12	55	30	22	77	5	26	53	73	39	51	81	35	26	12	43	67
    .word 8	50	15	2	93	83	98	87	55	69	46	74	92	87	41	36	36	65	20	38	8	77	87	65	87
    .word 34	52	11	14	64	13	87	20	76	76	38	4	2	78	100	6	43	63	12	53	23	53	87	98	6
.bss
.text
la t0,v
li s1,100

li s0,100
bucle:
    lw a1,0,t0
    
    addi t0,t0,4
    addi s0,s0,-1
    
    add a3,a3,a1
    lw a1,0,t0
    
    addi t0,t0,4
    addi s0,s0,-1
    
    add a3,a3,a1
    lw a1,0,t0
    
    addi t0,t0,4
    addi s0,s0,-1
    
    add a3,a3,a1
    lw a1,0,t0
    
    addi t0,t0,4
    addi s0,s0,-1
    
    add a3,a3,a1
    blt zero,s0,bucle
    
    div a3,a3,s1