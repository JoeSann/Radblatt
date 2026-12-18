cmake_minimum_required(VERSION 3.18)
project(radblatt C)
add_library(radblatt SHARED ring.c)
target_link_options(radblatt PRIVATE "-Wl,-z,max-page-size=16384")
